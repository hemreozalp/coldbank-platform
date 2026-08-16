package com.coldchain.monitoring.model;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public record MonitoringPolicyState(
        UUID shipmentId,
        String deviceId,
        String status,
        BigDecimal minTemperature,
        BigDecimal maxTemperature,
        BigDecimal minHumidity,
        BigDecimal maxHumidity,
        long allowedViolationSeconds,
        long expectedTelemetryIntervalSeconds,
        int lowBatteryThreshold,
        int maxRouteDeviationMeters,
        List<RoutePoint> routePoints
) {
    public boolean isInTransit() {
        return "IN_TRANSIT".equals(status);
    }
}

