package com.coldchain.telemetry.event;

import java.time.Instant;
import java.util.UUID;

public record TelemetryReceivedEvent(
        UUID eventId,
        String eventType,
        int eventVersion,
        Instant occurredAt,
        String producer,
        UUID correlationId,
        TelemetryPayload payload
) {
    public static TelemetryReceivedEvent create(TelemetryPayload payload, UUID correlationId) {
        return new TelemetryReceivedEvent(
                UUID.randomUUID(),
                "TELEMETRY_RECEIVED",
                1,
                payload.receivedAt(),
                "telemetry-ingestion-service",
                correlationId,
                payload
        );
    }
}

