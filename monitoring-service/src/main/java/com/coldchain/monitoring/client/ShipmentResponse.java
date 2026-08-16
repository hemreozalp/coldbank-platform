package com.coldchain.monitoring.client;

import com.coldchain.monitoring.model.MonitoringPolicyState;
import com.coldchain.monitoring.model.RoutePoint;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public record ShipmentResponse(
        UUID id,
        String deviceId,
        String status,
        MonitoringPolicyResponse monitoringPolicy
) {
    public MonitoringPolicyState toPolicy() {
        return new MonitoringPolicyState(
                id, deviceId, status,
                monitoringPolicy.minTemperature(), monitoringPolicy.maxTemperature(),
                monitoringPolicy.minHumidity(), monitoringPolicy.maxHumidity(),
                monitoringPolicy.allowedViolationSeconds(),
                monitoringPolicy.expectedTelemetryIntervalSeconds(),
                monitoringPolicy.lowBatteryThreshold(),
                monitoringPolicy.maxRouteDeviationMeters(),
                monitoringPolicy.routePoints() == null ? List.of() : monitoringPolicy.routePoints()
        );
    }

    public record MonitoringPolicyResponse(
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
    }
}
