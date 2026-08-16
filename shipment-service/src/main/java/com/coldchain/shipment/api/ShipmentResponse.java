package com.coldchain.shipment.api;

import com.coldchain.shipment.domain.ShipmentStatus;

import java.time.Instant;
import java.util.UUID;

public record ShipmentResponse(
        UUID id,
        String trackingCode,
        String productType,
        String originName,
        String destinationName,
        String deviceId,
        ShipmentStatus status,
        MonitoringPolicyResponse monitoringPolicy,
        long version,
        Instant createdAt,
        Instant updatedAt
) {
}

