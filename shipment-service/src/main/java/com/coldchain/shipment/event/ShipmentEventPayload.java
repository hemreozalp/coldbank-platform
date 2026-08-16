package com.coldchain.shipment.event;

import com.coldchain.shipment.api.RoutePointResponse;
import com.coldchain.shipment.domain.Shipment;
import com.coldchain.shipment.domain.ShipmentStatus;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public record ShipmentEventPayload(
        UUID shipmentId,
        String trackingCode,
        String productType,
        String deviceId,
        ShipmentStatus status,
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
    public static ShipmentEventPayload from(Shipment shipment) {
        List<RoutePointResponse> route = shipment.getRoutePoints().stream()
                .map(point -> new RoutePointResponse(point.getLatitude(), point.getLongitude()))
                .toList();
        return new ShipmentEventPayload(
                shipment.getId(),
                shipment.getTrackingCode(),
                shipment.getProductType(),
                shipment.getDeviceId(),
                shipment.getStatus(),
                shipment.getMinTemperature(),
                shipment.getMaxTemperature(),
                shipment.getMinHumidity(),
                shipment.getMaxHumidity(),
                shipment.getAllowedViolationSeconds(),
                shipment.getExpectedTelemetryIntervalSeconds(),
                shipment.getLowBatteryThreshold(),
                shipment.getMaxRouteDeviationMeters(),
                route
        );
    }
}

