package com.coldchain.shipment.api;

import com.coldchain.shipment.domain.ShipmentStatus;
import com.coldchain.shipment.event.ShipmentEventType;
import com.coldchain.shipment.service.ShipmentService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/shipments")
public class ShipmentController {

    private final ShipmentService shipmentService;

    public ShipmentController(ShipmentService shipmentService) {
        this.shipmentService = shipmentService;
    }

    @PostMapping
    ResponseEntity<ShipmentResponse> create(@Valid @RequestBody CreateShipmentRequest request) {
        ShipmentResponse response = shipmentService.create(request);
        return ResponseEntity.created(URI.create("/api/v1/shipments/" + response.id())).body(response);
    }

    @GetMapping("/{id}")
    ShipmentResponse get(@PathVariable UUID id) {
        return shipmentService.get(id);
    }

    @GetMapping
    Page<ShipmentResponse> list(
            @RequestParam(required = false) ShipmentStatus status,
            @RequestParam(required = false) String deviceId,
            Pageable pageable
    ) {
        return shipmentService.list(status, deviceId, pageable);
    }

    @PutMapping("/{id}/device")
    ShipmentResponse assignDevice(@PathVariable UUID id, @Valid @RequestBody AssignDeviceRequest request) {
        return shipmentService.assignDevice(id, request.deviceId());
    }

    @PutMapping("/{id}/monitoring-policy")
    ShipmentResponse updatePolicy(@PathVariable UUID id,
                                  @Valid @RequestBody MonitoringPolicyRequest request) {
        return shipmentService.updatePolicy(id, request);
    }

    @PostMapping("/{id}/start")
    ShipmentResponse start(@PathVariable UUID id) {
        return shipmentService.transition(id, ShipmentEventType.SHIPMENT_STARTED);
    }

    @PostMapping("/{id}/deliver")
    ShipmentResponse deliver(@PathVariable UUID id) {
        return shipmentService.transition(id, ShipmentEventType.SHIPMENT_DELIVERED);
    }

    @PostMapping("/{id}/cancel")
    ShipmentResponse cancel(@PathVariable UUID id) {
        return shipmentService.transition(id, ShipmentEventType.SHIPMENT_CANCELLED);
    }

    @PostMapping("/{id}/quarantine")
    ShipmentResponse quarantine(@PathVariable UUID id) {
        return shipmentService.transition(id, ShipmentEventType.SHIPMENT_QUARANTINED);
    }
}

