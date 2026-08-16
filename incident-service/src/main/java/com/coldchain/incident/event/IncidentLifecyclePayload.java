package com.coldchain.incident.event;

import com.coldchain.incident.domain.Incident;
import com.coldchain.incident.domain.IncidentSeverity;
import com.coldchain.incident.domain.IncidentStatus;
import com.coldchain.incident.domain.IncidentType;

import java.time.Instant;
import java.util.UUID;

public record IncidentLifecyclePayload(
        UUID incidentId,
        UUID violationId,
        UUID shipmentId,
        IncidentType type,
        IncidentSeverity severity,
        IncidentStatus status,
        Instant detectedAt,
        Instant recoveredAt,
        Instant acknowledgedAt,
        Instant resolvedAt
) {
    public static IncidentLifecyclePayload from(Incident incident) {
        return new IncidentLifecyclePayload(
                incident.getId(), incident.getViolationId(), incident.getShipmentId(),
                incident.getType(), incident.getSeverity(), incident.getStatus(),
                incident.getDetectedAt(), incident.getRecoveredAt(), incident.getAcknowledgedAt(),
                incident.getResolvedAt()
        );
    }
}
