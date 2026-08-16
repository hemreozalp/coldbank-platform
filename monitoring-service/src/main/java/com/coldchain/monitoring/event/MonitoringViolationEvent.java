package com.coldchain.monitoring.event;

import java.time.Instant;
import java.nio.charset.StandardCharsets;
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
    public static MonitoringViolationEvent detected(ViolationPayload payload) {
        return new MonitoringViolationEvent(
                stableId(payload.violationId(), "detected"), "ViolationDetected", 1, Instant.now(),
                "monitoring-service", UUID.randomUUID(), payload
        );
    }

    public static MonitoringViolationEvent recovered(ViolationPayload payload) {
        return new MonitoringViolationEvent(
                stableId(payload.violationId(), "recovered"), "ViolationRecovered", 1, Instant.now(),
                "monitoring-service", UUID.randomUUID(), payload
        );
    }

    private static UUID stableId(UUID violationId, String transition) {
        return UUID.nameUUIDFromBytes((violationId + ":" + transition).getBytes(StandardCharsets.UTF_8));
    }
}
