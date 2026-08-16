package com.coldchain.incident.event;

import com.coldchain.incident.domain.IncidentSeverity;
import com.coldchain.incident.domain.IncidentType;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record ViolationPayload(
        UUID violationId,
        UUID shipmentId,
        String deviceId,
        IncidentType type,
        IncidentSeverity severity,
        BigDecimal observedValue,
        BigDecimal minimumAllowed,
        BigDecimal maximumAllowed,
        Instant startedAt,
        Instant detectedAt,
        Instant recoveredAt,
        UUID readingId
) {
}
