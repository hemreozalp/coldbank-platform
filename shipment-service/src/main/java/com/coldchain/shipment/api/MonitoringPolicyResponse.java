package com.coldchain.shipment.api;

import java.math.BigDecimal;
import java.util.List;

public record MonitoringPolicyResponse(
        BigDecimal minTemperature,
        BigDecimal maxTemperature,
        BigDecimal minHumidity,
        BigDecimal maxHumidity,
        long allowedViolationSeconds,
        long expectedTelemetryIntervalSeconds,
        int lowBatteryThreshold,
        int maxRouteDeviationMeters,
        List<RoutePointResponse> routePoints
) {
}

