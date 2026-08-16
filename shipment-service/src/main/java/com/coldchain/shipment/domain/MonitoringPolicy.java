package com.coldchain.shipment.domain;

import java.math.BigDecimal;

public record MonitoringPolicy(
        BigDecimal minTemperature,
        BigDecimal maxTemperature,
        BigDecimal minHumidity,
        BigDecimal maxHumidity,
        long allowedViolationSeconds,
        long expectedTelemetryIntervalSeconds,
        int lowBatteryThreshold,
        int maxRouteDeviationMeters
) {
    public MonitoringPolicy {
        if (minTemperature.compareTo(maxTemperature) >= 0) {
            throw new IllegalArgumentException("Minimum temperature must be lower than maximum temperature");
        }
        if (minHumidity.compareTo(maxHumidity) >= 0) {
            throw new IllegalArgumentException("Minimum humidity must be lower than maximum humidity");
        }
    }
}

