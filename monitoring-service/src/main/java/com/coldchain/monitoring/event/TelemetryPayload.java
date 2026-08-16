package com.coldchain.monitoring.event;

import com.coldchain.monitoring.model.LatestTelemetry;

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
    public LatestTelemetry toLatest() {
        return new LatestTelemetry(
                readingId, shipmentId, deviceId, temperature, humidity, latitude,
                longitude, batteryLevel, doorOpen, recordedAt, receivedAt
        );
    }
}

