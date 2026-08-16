package com.coldchain.history.event;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record TelemetryPayload(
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
