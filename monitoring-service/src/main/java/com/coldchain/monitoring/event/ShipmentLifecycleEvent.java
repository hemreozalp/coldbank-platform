package com.coldchain.monitoring.event;

import java.time.Instant;
import java.util.UUID;

public record ShipmentLifecycleEvent(
        UUID eventId,
        String eventType,
        int eventVersion,
        Instant occurredAt,
        String producer,
        UUID correlationId,
        ShipmentEventPayload payload
) {
}
