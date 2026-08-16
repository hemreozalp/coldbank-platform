package com.coldchain.simulator.client;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record TelemetryReading(
        UUID readingId,
        UUID shipmentId,
        String deviceId,
        BigDecimal temperature,
        BigDecimal humidity,
        BigDecimal latitude,
        BigDecimal longitude,
        BigDecimal batteryLevel,
        boolean doorOpen,
        Instant recordedAt
) {
}

