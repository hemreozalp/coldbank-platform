package com.coldchain.shipment.event;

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
    public static ShipmentLifecycleEvent from(ShipmentChanged changed) {
        return new ShipmentLifecycleEvent(
                UUID.randomUUID(),
                changed.type().name(),
                1,
                Instant.now(),
                "shipment-service",
                changed.correlationId(),
                changed.payload()
        );
    }
}

