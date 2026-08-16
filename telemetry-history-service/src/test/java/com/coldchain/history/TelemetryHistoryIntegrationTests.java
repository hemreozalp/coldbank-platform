package com.coldchain.history;

import com.coldchain.history.event.TelemetryPayload;
import com.coldchain.history.event.TelemetryReceivedEvent;
import com.coldchain.history.repository.TelemetryReadingRepository;
import com.coldchain.history.service.TelemetryHistoryService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@Import(TestcontainersConfiguration.class)
@SpringBootTest
class TelemetryHistoryIntegrationTests {

    private static final UUID SHIPMENT_ID = UUID.fromString("00000000-0000-0000-0000-000000000501");

    @Autowired
    TelemetryHistoryService service;

    @Autowired
    TelemetryReadingRepository repository;

    @BeforeEach
    void cleanDatabase() {
        repository.deleteAll();
    }

    @Test
    void duplicateReadingIsStoredOnce() {
        TelemetryReceivedEvent event = reading(Instant.parse("2026-08-15T10:00:00Z"), "5", "40");
        service.store(event);
        service.store(event);
        assertThat(repository.count()).isEqualTo(1);
    }

    @Test
    void outOfOrderReadingsAreReturnedByRecordedTime() {
        Instant start = Instant.parse("2026-08-15T10:00:00Z");
        service.store(reading(start.plusSeconds(20), "7", "60"));
        service.store(reading(start, "3", "40"));
        service.store(reading(start.plusSeconds(10), "5", "50"));

        var page = service.readings(SHIPMENT_ID, start, start.plusSeconds(30), 0, 20);
        assertThat(page.getContent()).extracting(item -> item.recordedAt())
                .containsExactly(start, start.plusSeconds(10), start.plusSeconds(20));
    }

    @Test
    void summaryCalculatesMinMaxAndAverageForRange() {
        Instant start = Instant.parse("2026-08-15T10:00:00Z");
        service.store(reading(start, "2", "30"));
        service.store(reading(start.plusSeconds(10), "5", "50"));
        service.store(reading(start.plusSeconds(20), "8", "70"));
        service.store(reading(start.plusSeconds(40), "50", "90"));

        var summary = service.summary(SHIPMENT_ID, start, start.plusSeconds(20));
        assertThat(summary.readingCount()).isEqualTo(3);
        assertThat(summary.minimumTemperature()).isEqualByComparingTo("2");
        assertThat(summary.maximumTemperature()).isEqualByComparingTo("8");
        assertThat(summary.averageTemperature()).isEqualByComparingTo("5");
        assertThat(summary.averageHumidity()).isEqualByComparingTo("50");
    }

    private TelemetryReceivedEvent reading(Instant recordedAt, String temperature, String humidity) {
        Instant receivedAt = recordedAt.plusMillis(100);
        TelemetryPayload payload = new TelemetryPayload(
                UUID.randomUUID(), SHIPMENT_ID, "sensor-history",
                new BigDecimal(temperature), new BigDecimal(humidity),
                new BigDecimal("41.0082"), new BigDecimal("28.9784"),
                new BigDecimal("80"), false, recordedAt, receivedAt
        );
        return new TelemetryReceivedEvent(
                UUID.randomUUID(), "TelemetryReadingReceived", 1, receivedAt,
                "telemetry-ingestion-service", UUID.randomUUID(), payload
        );
    }
}
