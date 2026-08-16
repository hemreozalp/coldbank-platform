package com.coldchain.incident.api;

import com.coldchain.incident.domain.Incident;
import com.coldchain.incident.domain.IncidentSeverity;
import com.coldchain.incident.domain.IncidentStatus;
import com.coldchain.incident.domain.IncidentType;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record IncidentResponse(
        UUID id,
        UUID violationId,
        UUID shipmentId,
        String deviceId,
        IncidentType type,
        IncidentSeverity severity,
        IncidentStatus status,
        UUID sourceEventId,
        BigDecimal observedValue,
        BigDecimal minimumAllowed,
        BigDecimal maximumAllowed,
        Instant startedAt,
        Instant detectedAt,
        Instant recoveredAt,
        Instant acknowledgedAt,
        Instant resolvedAt,
        Instant createdAt,
        Instant updatedAt,
        long version
) {
    public static IncidentResponse from(Incident incident) {
        return new IncidentResponse(
                incident.getId(), incident.getViolationId(), incident.getShipmentId(),
                incident.getDeviceId(), incident.getType(), incident.getSeverity(),
                incident.getStatus(), incident.getSourceEventId(), incident.getObservedValue(),
                incident.getMinimumAllowed(), incident.getMaximumAllowed(), incident.getStartedAt(),
                incident.getDetectedAt(), incident.getRecoveredAt(), incident.getAcknowledgedAt(),
                incident.getResolvedAt(), incident.getCreatedAt(), incident.getUpdatedAt(),
                incident.getVersion()
        );
    }
}
