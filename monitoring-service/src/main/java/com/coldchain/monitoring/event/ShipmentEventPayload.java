package com.coldchain.monitoring.event;

import com.coldchain.monitoring.model.MonitoringPolicyState;
import com.coldchain.monitoring.model.RoutePoint;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public record ShipmentEventPayload(
        UUID shipmentId,
        String trackingCode,
        String productType,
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
    public MonitoringPolicyState toPolicy() {
        return new MonitoringPolicyState(
                shipmentId, deviceId, status, minTemperature, maxTemperature,
                minHumidity, maxHumidity, allowedViolationSeconds,
                expectedTelemetryIntervalSeconds, lowBatteryThreshold,
                maxRouteDeviationMeters, routePoints == null ? List.of() : routePoints
        );
    }
}
