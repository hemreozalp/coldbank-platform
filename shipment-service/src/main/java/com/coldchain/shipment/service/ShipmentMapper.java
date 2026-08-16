package com.coldchain.shipment.service;

import com.coldchain.shipment.api.MonitoringPolicyResponse;
import com.coldchain.shipment.api.RoutePointResponse;
import com.coldchain.shipment.api.ShipmentResponse;
import com.coldchain.shipment.domain.Shipment;

final class ShipmentMapper {

    private ShipmentMapper() {
    }

    static ShipmentResponse toResponse(Shipment shipment) {
        var route = shipment.getRoutePoints().stream()
                .map(point -> new RoutePointResponse(point.getLatitude(), point.getLongitude()))
                .toList();
        var policy = new MonitoringPolicyResponse(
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
        return new ShipmentResponse(
                shipment.getId(),
                shipment.getTrackingCode(),
                shipment.getProductType(),
                shipment.getOriginName(),
                shipment.getDestinationName(),
                shipment.getDeviceId(),
                shipment.getStatus(),
                policy,
                shipment.getVersion(),
                shipment.getCreatedAt(),
                shipment.getUpdatedAt()
        );
    }
}

