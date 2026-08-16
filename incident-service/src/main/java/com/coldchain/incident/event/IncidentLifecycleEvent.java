package com.coldchain.incident.event;

import java.time.Instant;
import java.util.UUID;

public record IncidentLifecycleEvent(
        UUID eventId,
        String eventType,
        int eventVersion,
        Instant occurredAt,
        String producer,
        UUID correlationId,
        IncidentLifecyclePayload payload
) {
    public static IncidentLifecycleEvent from(IncidentChanged changed) {
        return new IncidentLifecycleEvent(
                UUID.randomUUID(), changed.type(), 1, Instant.now(), "incident-service",
                changed.correlationId(), IncidentLifecyclePayload.from(changed.incident())
        );
    }
}
