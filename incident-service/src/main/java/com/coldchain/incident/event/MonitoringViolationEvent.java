package com.coldchain.incident.event;

import java.time.Instant;
import java.util.UUID;

public record MonitoringViolationEvent(
        UUID eventId,
        String eventType,
        int eventVersion,
        Instant occurredAt,
        String producer,
        UUID correlationId,
        ViolationPayload payload
) {
}
