package com.coldchain.shipment.event;

import com.coldchain.shipment.domain.Shipment;

import java.util.UUID;

public record ShipmentChanged(
        ShipmentEventType type,
        UUID correlationId,
        ShipmentEventPayload payload
) {
    public static ShipmentChanged from(ShipmentEventType type, Shipment shipment) {
        return new ShipmentChanged(type, UUID.randomUUID(), ShipmentEventPayload.from(shipment));
    }
}

