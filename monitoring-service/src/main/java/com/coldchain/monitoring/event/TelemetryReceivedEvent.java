package com.coldchain.monitoring.event;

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
}

