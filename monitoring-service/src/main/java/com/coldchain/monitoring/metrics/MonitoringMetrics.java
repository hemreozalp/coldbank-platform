package com.coldchain.monitoring.metrics;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.stereotype.Component;

@Component
public class MonitoringMetrics {

    private final Counter violations;
    private final Counter duplicates;
    private final Counter outOfOrder;

    public MonitoringMetrics(MeterRegistry registry) {
        violations = Counter.builder("coldbank.monitoring.violations")
                .description("Detected monitoring violations").register(registry);
        duplicates = Counter.builder("coldbank.monitoring.duplicates")
                .description("Duplicate telemetry readings ignored").register(registry);
        outOfOrder = Counter.builder("coldbank.monitoring.out_of_order")
                .description("Late telemetry readings ignored for live state").register(registry);
    }

    public void violation() { violations.increment(); }
    public void duplicate() { duplicates.increment(); }
    public void outOfOrder() { outOfOrder.increment(); }
}
