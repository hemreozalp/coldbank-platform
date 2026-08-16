package com.coldchain.history.api;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record TelemetrySummaryResponse(
        UUID shipmentId,
        long readingCount,
        Instant firstRecordedAt,
        Instant lastRecordedAt,
        BigDecimal minimumTemperature,
        BigDecimal maximumTemperature,
        BigDecimal averageTemperature,
        BigDecimal minimumHumidity,
        BigDecimal maximumHumidity,
        BigDecimal averageHumidity
) {
}
