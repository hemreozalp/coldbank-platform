package com.coldchain.monitoring.event;

import com.coldchain.monitoring.model.ViolationType;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class MonitoringViolationEventTests {

    @Test
    void retriesUseStableEventIdForSameViolationTransition() {
        ViolationPayload payload = new ViolationPayload(
                UUID.randomUUID(), UUID.randomUUID(), "sensor-1",
                ViolationType.SENSOR_OFFLINE, "HIGH", null, null, null,
                Instant.parse("2026-08-15T10:00:00Z"),
                Instant.parse("2026-08-15T10:01:00Z"), null, null);

        assertThat(MonitoringViolationEvent.detected(payload).eventId())
                .isEqualTo(MonitoringViolationEvent.detected(payload).eventId());
        assertThat(MonitoringViolationEvent.recovered(payload).eventId())
                .isNotEqualTo(MonitoringViolationEvent.detected(payload).eventId());
    }
}
