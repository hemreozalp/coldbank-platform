package com.coldchain.history.service;

import com.coldchain.history.api.TelemetryReadingResponse;
import com.coldchain.history.api.TelemetrySummaryResponse;
import com.coldchain.history.domain.TelemetryReading;
import com.coldchain.history.event.TelemetryReceivedEvent;
import com.coldchain.history.repository.TelemetryReadingRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Service
public class TelemetryHistoryService {

    private static final Instant BEGINNING = Instant.parse("1970-01-01T00:00:00Z");
    private static final Instant END = Instant.parse("9999-12-31T23:59:59Z");

    private final TelemetryReadingRepository repository;

    public TelemetryHistoryService(TelemetryReadingRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public void store(TelemetryReceivedEvent event) {
        if (repository.existsById(event.payload().readingId())) {
            return;
        }
        repository.save(TelemetryReading.from(event, Instant.now()));
    }

    @Transactional(readOnly = true)
    public Page<TelemetryReadingResponse> readings(
            UUID shipmentId, Instant from, Instant to, int page, int size
    ) {
        validateRangeAndPage(from, to, page, size);
        return repository.findByShipmentIdAndRecordedAtBetweenOrderByRecordedAtAsc(
                        shipmentId, lowerBound(from), upperBound(to), PageRequest.of(page, size))
                .map(TelemetryReadingResponse::from);
    }

    @Transactional(readOnly = true)
    public TelemetrySummaryResponse summary(UUID shipmentId, Instant from, Instant to) {
        validateRangeAndPage(from, to, 0, 1);
        Object[] values = repository.summarize(shipmentId, lowerBound(from), upperBound(to)).getFirst();
        return new TelemetrySummaryResponse(
                shipmentId, ((Number) values[0]).longValue(),
                (Instant) values[1], (Instant) values[2],
                decimal(values[3]), decimal(values[4]), decimal(values[5]),
                decimal(values[6]), decimal(values[7]), decimal(values[8])
        );
    }

    private void validateRangeAndPage(Instant from, Instant to, int page, int size) {
        if (page < 0) {
            throw new IllegalArgumentException("page must be zero or greater");
        }
        if (size < 1 || size > 500) {
            throw new IllegalArgumentException("size must be between 1 and 500");
        }
        if (from != null && to != null && from.isAfter(to)) {
            throw new IllegalArgumentException("from must not be after to");
        }
    }

    private Instant lowerBound(Instant from) {
        return from == null ? BEGINNING : from;
    }

    private Instant upperBound(Instant to) {
        return to == null ? END : to;
    }

    private BigDecimal decimal(Object value) {
        return value == null ? null : new BigDecimal(value.toString());
    }
}
