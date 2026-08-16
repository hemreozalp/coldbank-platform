package com.coldchain.monitoring.service;

import com.coldchain.monitoring.client.ShipmentClient;
import com.coldchain.monitoring.event.MonitoringViolationEvent;
import com.coldchain.monitoring.event.ShipmentLifecycleEvent;
import com.coldchain.monitoring.event.TelemetryReceivedEvent;
import com.coldchain.monitoring.event.ViolationPayload;
import com.coldchain.monitoring.event.ViolationPublisher;
import com.coldchain.monitoring.model.LatestTelemetry;
import com.coldchain.monitoring.model.MonitoringPolicyState;
import com.coldchain.monitoring.model.ViolationState;
import com.coldchain.monitoring.model.ViolationType;
import com.coldchain.monitoring.metrics.MonitoringMetrics;
import com.coldchain.monitoring.store.MonitoringStateStore;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

@Service
public class MonitoringProcessor {

    private final MonitoringStateStore stateStore;
    private final ShipmentClient shipmentClient;
    private final ViolationPublisher publisher;
    private final RouteDistanceCalculator routeDistanceCalculator;
    private final MonitoringMetrics metrics;

    public MonitoringProcessor(
            MonitoringStateStore stateStore,
            ShipmentClient shipmentClient,
            ViolationPublisher publisher,
            RouteDistanceCalculator routeDistanceCalculator,
            MonitoringMetrics metrics
    ) {
        this.stateStore = stateStore;
        this.shipmentClient = shipmentClient;
        this.publisher = publisher;
        this.routeDistanceCalculator = routeDistanceCalculator;
        this.metrics = metrics;
    }

    public void processShipment(ShipmentLifecycleEvent event) {
        MonitoringPolicyState policy = event.payload().toPolicy();
        stateStore.savePolicy(policy);
        if (policy.isInTransit() && policy.deviceId() != null) {
            stateStore.scheduleHeartbeat(
                    policy.shipmentId(), policy.deviceId(), heartbeatDueAt(policy, Instant.now()));
        } else if (policy.deviceId() != null) {
            stateStore.removeHeartbeat(policy.shipmentId(), policy.deviceId());
        }
    }

    public void processTelemetry(TelemetryReceivedEvent event) {
        var reading = event.payload();
        if (!stateStore.claimReading(reading.readingId())) {
            metrics.duplicate();
            return;
        }

        try {
            MonitoringPolicyState policy = stateStore.getPolicy(reading.shipmentId())
                    .orElseGet(() -> loadAndCachePolicy(reading.shipmentId()));

            Optional<LatestTelemetry> current = stateStore.getLatest(reading.shipmentId());
            if (current.isPresent() && !reading.recordedAt().isAfter(current.get().recordedAt())) {
                metrics.outOfOrder();
                return;
            }

            stateStore.saveLatest(reading.toLatest());
            if (!policy.isInTransit() || !reading.deviceId().equals(policy.deviceId())) {
                return;
            }

            recoverOfflineIfNecessary(policy, reading.readingId(), reading.recordedAt());
            stateStore.scheduleHeartbeat(
                    policy.shipmentId(), policy.deviceId(), heartbeatDueAt(policy, Instant.now()));

            evaluateThreshold(
                    policy, ViolationType.TEMPERATURE, reading.temperature(),
                    policy.minTemperature(), policy.maxTemperature(),
                    reading.readingId(), reading.recordedAt());
            evaluateThreshold(
                    policy, ViolationType.HUMIDITY, reading.humidity(),
                    policy.minHumidity(), policy.maxHumidity(),
                    reading.readingId(), reading.recordedAt());
            evaluateThreshold(
                    policy, ViolationType.LOW_BATTERY, reading.batteryLevel(),
                    BigDecimal.valueOf(policy.lowBatteryThreshold()), BigDecimal.valueOf(100),
                    reading.readingId(), reading.recordedAt());
            evaluateThreshold(
                    policy, ViolationType.UNAUTHORIZED_DOOR_OPEN,
                    reading.doorOpen() ? BigDecimal.ONE : BigDecimal.ZERO,
                    BigDecimal.ZERO, BigDecimal.ZERO,
                    reading.readingId(), reading.recordedAt());
            routeDistanceCalculator.distanceMeters(
                            reading.latitude(), reading.longitude(), policy.routePoints())
                    .ifPresent(distance -> evaluateThreshold(
                            policy, ViolationType.ROUTE_DEVIATION, BigDecimal.valueOf(distance),
                            BigDecimal.ZERO, BigDecimal.valueOf(policy.maxRouteDeviationMeters()),
                            reading.readingId(), reading.recordedAt()));
        } catch (RuntimeException exception) {
            stateStore.releaseReading(reading.readingId());
            throw exception;
        }
    }

    @Scheduled(fixedDelay = 15_000)
    public void detectOfflineSensors() {
        Instant now = Instant.now();
        for (MonitoringStateStore.HeartbeatDue due : stateStore.dueHeartbeats(now, 500)) {
            MonitoringPolicyState policy = stateStore.getPolicy(due.shipmentId())
                    .orElseGet(() -> loadAndCachePolicy(due.shipmentId()));
            if (!policy.isInTransit() || !due.deviceId().equals(policy.deviceId())) {
                stateStore.removeHeartbeat(due.shipmentId(), due.deviceId());
                continue;
            }
            if (stateStore.getViolation(due.shipmentId(), ViolationType.SENSOR_OFFLINE).isEmpty()) {
                ViolationState state = new ViolationState(UUID.randomUUID(), now, true);
                ViolationPayload payload = violationPayload(
                        state, policy, ViolationType.SENSOR_OFFLINE, null, null, null,
                        null, now, null);
                publisher.publish(MonitoringViolationEvent.detected(payload));
                stateStore.saveViolation(due.shipmentId(), ViolationType.SENSOR_OFFLINE, state);
            }
        }
    }

    private MonitoringPolicyState loadAndCachePolicy(UUID shipmentId) {
        MonitoringPolicyState policy = shipmentClient.getPolicy(shipmentId);
        stateStore.savePolicy(policy);
        return policy;
    }

    private void evaluateThreshold(
            MonitoringPolicyState policy,
            ViolationType type,
            BigDecimal value,
            BigDecimal minimum,
            BigDecimal maximum,
            UUID readingId,
            Instant recordedAt
    ) {
        boolean outsideRange = value.compareTo(minimum) < 0 || value.compareTo(maximum) > 0;
        Optional<ViolationState> existing = stateStore.getViolation(policy.shipmentId(), type);

        if (!outsideRange) {
            recoverThreshold(existing, policy, type, value, minimum, maximum, readingId, recordedAt);
            return;
        }

        ViolationState state = existing.orElseGet(
                () -> new ViolationState(UUID.randomUUID(), recordedAt, false));
        if (!state.detected()
                && !recordedAt.isBefore(state.startedAt().plusSeconds(policy.allowedViolationSeconds()))) {
            ViolationPayload payload = violationPayload(
                    state, policy, type, value, minimum, maximum, readingId, recordedAt, null);
            publisher.publish(MonitoringViolationEvent.detected(payload));
            state = state.markDetected();
        }
        stateStore.saveViolation(policy.shipmentId(), type, state);
    }

    private void recoverThreshold(
            Optional<ViolationState> existing,
            MonitoringPolicyState policy,
            ViolationType type,
            BigDecimal value,
            BigDecimal minimum,
            BigDecimal maximum,
            UUID readingId,
            Instant recordedAt
    ) {
        if (existing.isEmpty()) {
            return;
        }
        ViolationState state = existing.get();
        if (state.detected()) {
            ViolationPayload payload = violationPayload(
                    state, policy, type, value, minimum, maximum, readingId, null, recordedAt);
            publisher.publish(MonitoringViolationEvent.recovered(payload));
        }
        stateStore.deleteViolation(policy.shipmentId(), type);
    }

    private void recoverOfflineIfNecessary(
            MonitoringPolicyState policy,
            UUID readingId,
            Instant recordedAt
    ) {
        stateStore.getViolation(policy.shipmentId(), ViolationType.SENSOR_OFFLINE)
                .filter(ViolationState::detected)
                .ifPresent(state -> {
                    ViolationPayload payload = violationPayload(
                            state, policy, ViolationType.SENSOR_OFFLINE, null, null,
                            null, readingId, null, recordedAt);
                    publisher.publish(MonitoringViolationEvent.recovered(payload));
                    stateStore.deleteViolation(policy.shipmentId(), ViolationType.SENSOR_OFFLINE);
                });
    }

    private ViolationPayload violationPayload(
            ViolationState state,
            MonitoringPolicyState policy,
            ViolationType type,
            BigDecimal value,
            BigDecimal minimum,
            BigDecimal maximum,
            UUID readingId,
            Instant detectedAt,
            Instant recoveredAt
    ) {
        return new ViolationPayload(
                state.violationId(), policy.shipmentId(), policy.deviceId(), type, "HIGH",
                value, minimum, maximum, state.startedAt(), detectedAt, recoveredAt, readingId
        );
    }

    private Instant heartbeatDueAt(MonitoringPolicyState policy, Instant reference) {
        return reference.plus(Duration.ofSeconds(policy.expectedTelemetryIntervalSeconds() * 3));
    }
}
