package com.coldchain.telemetry.service;

import com.coldchain.telemetry.api.TelemetryAcceptedResponse;
import com.coldchain.telemetry.api.TelemetryReadingRequest;
import com.coldchain.telemetry.event.TelemetryPayload;
import com.coldchain.telemetry.event.TelemetryPublisher;
import com.coldchain.telemetry.event.TelemetryReceivedEvent;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

@Service
public class TelemetryIngestionService {

    private static final Duration MAX_FUTURE_DRIFT = Duration.ofMinutes(5);

    private final TelemetryPublisher publisher;

    public TelemetryIngestionService(TelemetryPublisher publisher) {
        this.publisher = publisher;
    }

    public TelemetryAcceptedResponse accept(TelemetryReadingRequest request, UUID correlationId) {
        Instant receivedAt = Instant.now();
        if (request.recordedAt().isAfter(receivedAt.plus(MAX_FUTURE_DRIFT))) {
            throw new IllegalArgumentException("recordedAt cannot be more than five minutes in the future");
        }
        TelemetryReceivedEvent event = TelemetryReceivedEvent.create(
                TelemetryPayload.from(request, receivedAt),
                correlationId == null ? UUID.randomUUID() : correlationId
        );
        publisher.publish(event);
        return new TelemetryAcceptedResponse(request.readingId(), event.eventId(), receivedAt);
    }
}

