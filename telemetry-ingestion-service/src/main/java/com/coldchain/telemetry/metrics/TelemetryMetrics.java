package com.coldchain.telemetry.metrics;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.stereotype.Component;

@Component
public class TelemetryMetrics {

    private final Counter accepted;
    private final Counter rejected;

    public TelemetryMetrics(MeterRegistry registry) {
        accepted = Counter.builder("coldbank.telemetry.accepted")
                .description("Telemetry readings acknowledged by Kafka").register(registry);
        rejected = Counter.builder("coldbank.telemetry.rejected")
                .description("Telemetry readings rejected by validation or infrastructure").register(registry);
    }

    public void accepted() { accepted.increment(); }
    public void rejected() { rejected.increment(); }
}
