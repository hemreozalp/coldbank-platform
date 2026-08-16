package com.coldchain.monitoring.model;

import java.time.Instant;
import java.util.UUID;

public record ViolationState(
        UUID violationId,
        Instant startedAt,
        boolean detected
) {
    public ViolationState markDetected() {
        return new ViolationState(violationId, startedAt, true);
    }
}
