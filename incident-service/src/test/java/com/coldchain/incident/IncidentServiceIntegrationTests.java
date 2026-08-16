package com.coldchain.incident;

import com.coldchain.incident.domain.IncidentSeverity;
import com.coldchain.incident.domain.IncidentStatus;
import com.coldchain.incident.domain.IncidentType;
import com.coldchain.incident.event.MonitoringViolationEvent;
import com.coldchain.incident.event.ViolationPayload;
import com.coldchain.incident.repository.IncidentRepository;
import com.coldchain.incident.service.IncidentService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.PageRequest;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@Import(TestcontainersConfiguration.class)
@SpringBootTest
class IncidentServiceIntegrationTests {

    @Autowired
    IncidentService service;

    @Autowired
    IncidentRepository repository;

    @BeforeEach
    void cleanDatabase() {
        repository.deleteAll();
    }

    @Test
    void duplicateDetectionCreatesOneIncident() {
        MonitoringViolationEvent event = detectedEvent();

        service.process(event);
        service.process(event);

        assertThat(repository.count()).isEqualTo(1);
    }

    @Test
    void recoveryDoesNotAutomaticallyResolveIncident() {
        MonitoringViolationEvent detected = detectedEvent();
        service.process(detected);
        service.process(recoveredEvent(detected));

        var incident = repository.findByViolationId(detected.payload().violationId()).orElseThrow();
        assertThat(incident.getRecoveredAt()).isNotNull();
        assertThat(incident.getStatus()).isEqualTo(IncidentStatus.OPEN);
    }

    @Test
    void acknowledgeResolveAndFilteringWork() {
        MonitoringViolationEvent event = detectedEvent();
        service.process(event);
        var incident = repository.findByViolationId(event.payload().violationId()).orElseThrow();

        service.acknowledge(incident.getId());
        service.resolve(incident.getId());

        var result = service.search(
                event.payload().shipmentId(), IncidentType.TEMPERATURE,
                IncidentSeverity.HIGH, IncidentStatus.RESOLVED, PageRequest.of(0, 20));
        assertThat(result.getTotalElements()).isEqualTo(1);
        assertThat(result.getContent().getFirst().resolvedAt()).isNotNull();
    }

    private MonitoringViolationEvent detectedEvent() {
        Instant now = Instant.parse("2026-08-15T10:00:00Z");
        ViolationPayload payload = new ViolationPayload(
                UUID.randomUUID(), UUID.randomUUID(), "sensor-101",
                IncidentType.TEMPERATURE, IncidentSeverity.HIGH,
                new BigDecimal("10.2"), new BigDecimal("2"), new BigDecimal("8"),
                now.minusSeconds(60), now, null, UUID.randomUUID()
        );
        return new MonitoringViolationEvent(
                UUID.randomUUID(), "ViolationDetected", 1, now,
                "monitoring-service", UUID.randomUUID(), payload
        );
    }

    private MonitoringViolationEvent recoveredEvent(MonitoringViolationEvent detected) {
        Instant now = detected.occurredAt().plusSeconds(30);
        ViolationPayload original = detected.payload();
        ViolationPayload payload = new ViolationPayload(
                original.violationId(), original.shipmentId(), original.deviceId(),
                original.type(), original.severity(), new BigDecimal("5"),
                original.minimumAllowed(), original.maximumAllowed(), original.startedAt(),
                null, now, UUID.randomUUID()
        );
        return new MonitoringViolationEvent(
                UUID.randomUUID(), "ViolationRecovered", 1, now,
                "monitoring-service", UUID.randomUUID(), payload
        );
    }
}
