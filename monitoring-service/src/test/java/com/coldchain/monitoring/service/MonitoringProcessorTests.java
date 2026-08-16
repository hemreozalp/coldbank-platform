package com.coldchain.monitoring.service;

import com.coldchain.monitoring.client.ShipmentClient;
import com.coldchain.monitoring.event.MonitoringViolationEvent;
import com.coldchain.monitoring.event.TelemetryPayload;
import com.coldchain.monitoring.event.TelemetryReceivedEvent;
import com.coldchain.monitoring.event.ViolationPublisher;
import com.coldchain.monitoring.model.MonitoringPolicyState;
import com.coldchain.monitoring.model.LatestTelemetry;
import com.coldchain.monitoring.model.ViolationState;
import com.coldchain.monitoring.model.ViolationType;
import com.coldchain.monitoring.metrics.MonitoringMetrics;
import com.coldchain.monitoring.store.MonitoringStateStore;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class MonitoringProcessorTests {

    private static final UUID SHIPMENT_ID = UUID.fromString("00000000-0000-0000-0000-000000000101");
    private static final String DEVICE_ID = "sensor-101";
    private static final Instant START = Instant.parse("2026-08-15T10:00:00Z");

    @Mock
    MonitoringStateStore stateStore;

    @Mock
    ShipmentClient shipmentClient;

    @Mock
    ViolationPublisher publisher;

    @Mock
    RouteDistanceCalculator routeDistanceCalculator;

    @Mock
    MonitoringMetrics metrics;

    private MonitoringProcessor processor;
    private Map<ViolationType, ViolationState> violations;

    @BeforeEach
    void setUp() {
        processor = new MonitoringProcessor(
                stateStore, shipmentClient, publisher, routeDistanceCalculator, metrics);
        violations = new EnumMap<>(ViolationType.class);
        MonitoringPolicyState policy = new MonitoringPolicyState(
                SHIPMENT_ID, DEVICE_ID, "IN_TRANSIT",
                new BigDecimal("2"), new BigDecimal("8"),
                new BigDecimal("30"), new BigDecimal("70"),
                60, 10, 20, 500, List.of()
        );
        when(stateStore.claimReading(any())).thenReturn(true);
        when(stateStore.getPolicy(SHIPMENT_ID)).thenReturn(Optional.of(policy));
        when(stateStore.getLatest(SHIPMENT_ID)).thenReturn(Optional.empty());
        when(stateStore.getViolation(eq(SHIPMENT_ID), any())).thenAnswer(invocation ->
                Optional.ofNullable(violations.get(invocation.getArgument(1))));
        doAnswer(invocation -> {
            violations.put(invocation.getArgument(1), invocation.getArgument(2));
            return null;
        }).when(stateStore).saveViolation(eq(SHIPMENT_ID), any(), any());
        doAnswer(invocation -> {
            violations.remove(invocation.getArgument(1));
            return null;
        }).when(stateStore).deleteViolation(eq(SHIPMENT_ID), any());
    }

    @Test
    void shortTemperatureDeviationDoesNotPublishViolation() {
        processor.processTelemetry(reading(new BigDecimal("10"), START));
        processor.processTelemetry(reading(new BigDecimal("5"), START.plusSeconds(30)));

        verify(publisher, never()).publish(any());
        assertThat(violations).doesNotContainKey(ViolationType.TEMPERATURE);
    }

    @Test
    void continuousViolationPublishesDetectedOnlyOnce() {
        processor.processTelemetry(reading(new BigDecimal("10"), START));
        processor.processTelemetry(reading(new BigDecimal("11"), START.plusSeconds(60)));
        processor.processTelemetry(reading(new BigDecimal("12"), START.plusSeconds(90)));

        ArgumentCaptor<MonitoringViolationEvent> events = ArgumentCaptor.forClass(MonitoringViolationEvent.class);
        verify(publisher).publish(events.capture());
        assertThat(events.getValue().eventType()).isEqualTo("ViolationDetected");
        assertThat(events.getValue().payload().type()).isEqualTo(ViolationType.TEMPERATURE);
    }

    @Test
    void returningToRangePublishesRecovery() {
        processor.processTelemetry(reading(new BigDecimal("10"), START));
        processor.processTelemetry(reading(new BigDecimal("11"), START.plusSeconds(60)));
        processor.processTelemetry(reading(new BigDecimal("5"), START.plusSeconds(61)));

        ArgumentCaptor<MonitoringViolationEvent> events = ArgumentCaptor.forClass(MonitoringViolationEvent.class);
        verify(publisher, org.mockito.Mockito.times(2)).publish(events.capture());
        assertThat(events.getAllValues()).extracting(MonitoringViolationEvent::eventType)
                .containsExactly("ViolationDetected", "ViolationRecovered");
    }

    @Test
    void duplicateReadingIsIgnored() {
        when(stateStore.claimReading(any())).thenReturn(false);

        processor.processTelemetry(reading(new BigDecimal("10"), START));

        verify(stateStore, never()).getPolicy(any());
        verify(publisher, never()).publish(any());
    }

    @Test
    void outOfOrderReadingDoesNotMoveLatestStateBackwards() {
        TelemetryReceivedEvent oldReading = reading(new BigDecimal("10"), START);
        LatestTelemetry newer = new LatestTelemetry(
                UUID.randomUUID(), SHIPMENT_ID, DEVICE_ID, new BigDecimal("5"),
                new BigDecimal("50"), new BigDecimal("41"), new BigDecimal("29"),
                new BigDecimal("90"), false, START.plusSeconds(30), START.plusSeconds(31));
        when(stateStore.getLatest(SHIPMENT_ID)).thenReturn(Optional.of(newer));

        processor.processTelemetry(oldReading);

        verify(stateStore, never()).saveLatest(any());
        verify(publisher, never()).publish(any());
    }

    private TelemetryReceivedEvent reading(BigDecimal temperature, Instant recordedAt) {
        TelemetryPayload payload = new TelemetryPayload(
                UUID.randomUUID(), SHIPMENT_ID, DEVICE_ID, temperature,
                new BigDecimal("50"), new BigDecimal("41.0082"),
                new BigDecimal("28.9784"), new BigDecimal("90"), false,
                recordedAt, recordedAt.plusMillis(100)
        );
        return new TelemetryReceivedEvent(
                UUID.randomUUID(), "TelemetryReadingReceived", 1,
                recordedAt.plusMillis(100), "telemetry-ingestion-service", UUID.randomUUID(), payload
        );
    }
}
