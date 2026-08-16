package com.coldchain.telemetry.event;

import com.coldchain.telemetry.api.TelemetryReadingRequest;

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
    public static TelemetryPayload from(TelemetryReadingRequest request, Instant receivedAt) {
        return new TelemetryPayload(
                request.readingId(),
                request.shipmentId(),
                request.deviceId().trim(),
                request.temperature(),
                request.humidity(),
                request.latitude(),
                request.longitude(),
                request.batteryLevel(),
                request.doorOpen(),
                request.recordedAt(),
                receivedAt
        );
    }
}

