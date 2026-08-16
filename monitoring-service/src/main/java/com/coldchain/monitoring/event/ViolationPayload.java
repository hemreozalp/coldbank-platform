package com.coldchain.monitoring.event;

import com.coldchain.monitoring.model.ViolationType;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record ViolationPayload(
        UUID violationId,
        UUID shipmentId,
        String deviceId,
        ViolationType type,
        String severity,
        BigDecimal observedValue,
        BigDecimal minimumAllowed,
        BigDecimal maximumAllowed,
        Instant startedAt,
        Instant detectedAt,
        Instant recoveredAt,
        UUID readingId
) {
}
