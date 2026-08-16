package com.coldchain.incident.service;

import com.coldchain.incident.api.IncidentResponse;
import com.coldchain.incident.domain.Incident;
import com.coldchain.incident.domain.IncidentSeverity;
import com.coldchain.incident.domain.IncidentStatus;
import com.coldchain.incident.domain.IncidentType;
import com.coldchain.incident.error.ResourceNotFoundException;
import com.coldchain.incident.event.IncidentChanged;
import com.coldchain.incident.event.MonitoringViolationEvent;
import com.coldchain.incident.repository.IncidentRepository;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Service
public class IncidentService {

    private final IncidentRepository repository;
    private final ApplicationEventPublisher eventPublisher;

    public IncidentService(IncidentRepository repository, ApplicationEventPublisher eventPublisher) {
        this.repository = repository;
        this.eventPublisher = eventPublisher;
    }

    @Transactional
    public void process(MonitoringViolationEvent event) {
        if ("ViolationDetected".equals(event.eventType())) {
            createFrom(event);
        } else if ("ViolationRecovered".equals(event.eventType())) {
            markRecovered(event);
        } else {
            throw new IllegalArgumentException("Unsupported monitoring event type: " + event.eventType());
        }
    }

    @Transactional(readOnly = true)
    public IncidentResponse get(UUID id) {
        return IncidentResponse.from(find(id));
    }

    @Transactional(readOnly = true)
    public Page<IncidentResponse> search(
            UUID shipmentId, IncidentType type, IncidentSeverity severity,
            IncidentStatus status, Pageable pageable
    ) {
        return repository.search(shipmentId, type, severity, status, pageable)
                .map(IncidentResponse::from);
    }

    @Transactional
    public IncidentResponse acknowledge(UUID id) {
        Incident incident = find(id);
        incident.acknowledge(Instant.now());
        eventPublisher.publishEvent(new IncidentChanged("IncidentAcknowledged", incident, UUID.randomUUID()));
        return IncidentResponse.from(incident);
    }

    @Transactional
    public IncidentResponse resolve(UUID id) {
        Incident incident = find(id);
        incident.resolve(Instant.now());
        eventPublisher.publishEvent(new IncidentChanged("IncidentResolved", incident, UUID.randomUUID()));
        return IncidentResponse.from(incident);
    }

    private void createFrom(MonitoringViolationEvent event) {
        if (repository.findBySourceEventId(event.eventId()).isPresent()) {
            return;
        }
        Incident incident = repository.save(Incident.from(event.eventId(), event.payload(), Instant.now()));
        eventPublisher.publishEvent(new IncidentChanged("IncidentOpened", incident, event.correlationId()));
    }

    private void markRecovered(MonitoringViolationEvent event) {
        if (repository.existsByRecoveryEventId(event.eventId())) {
            return;
        }
        Incident incident = repository.findByViolationId(event.payload().violationId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Incident for violation was not found: " + event.payload().violationId()));
        incident.recover(event.eventId(), event.payload().recoveredAt(), Instant.now());
        eventPublisher.publishEvent(new IncidentChanged("IncidentRecovered", incident, event.correlationId()));
    }

    private Incident find(UUID id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Incident was not found: " + id));
    }
}
