package com.coldchain.telemetry.api;

import java.time.Instant;
import java.util.UUID;

public record TelemetryAcceptedResponse(
        UUID readingId,
        UUID eventId,
        Instant acceptedAt
) {
}

