package com.coldchain.monitoring.model;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record LatestTelemetry(
        UUID readingId,
        UUID shipmentId,
        String deviceId,
        BigDecimal temperature,
        BigDecimal humidity,
        BigDecimal latitude,
        BigDecimal longitude,
        BigDecimal batteryLevel,
        boolean doorOpen,
        Instant recordedAt,
        Instant receivedAt
) {
}

