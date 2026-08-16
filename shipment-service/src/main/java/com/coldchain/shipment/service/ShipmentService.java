package com.coldchain.shipment.service;

import com.coldchain.shipment.api.CreateShipmentRequest;
import com.coldchain.shipment.api.MonitoringPolicyRequest;
import com.coldchain.shipment.api.ShipmentResponse;
import com.coldchain.shipment.domain.MonitoringPolicy;
import com.coldchain.shipment.domain.RoutePoint;
import com.coldchain.shipment.domain.Shipment;
import com.coldchain.shipment.domain.ShipmentStatus;
import com.coldchain.shipment.error.ConflictException;
import com.coldchain.shipment.error.ResourceNotFoundException;
import com.coldchain.shipment.event.ShipmentChanged;
import com.coldchain.shipment.event.ShipmentEventType;
import com.coldchain.shipment.repository.ShipmentRepository;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

@Service
public class ShipmentService {

    private static final Set<ShipmentStatus> ACTIVE_DEVICE_STATUSES =
            Set.of(ShipmentStatus.READY, ShipmentStatus.IN_TRANSIT);

    private final ShipmentRepository repository;
    private final ApplicationEventPublisher eventPublisher;

    public ShipmentService(ShipmentRepository repository, ApplicationEventPublisher eventPublisher) {
        this.repository = repository;
        this.eventPublisher = eventPublisher;
    }

    @Transactional
    public ShipmentResponse create(CreateShipmentRequest request) {
        String trackingCode = request.trackingCode().trim().toUpperCase(Locale.ROOT);
        if (repository.existsByTrackingCode(trackingCode)) {
            throw new ConflictException("Tracking code already exists: " + trackingCode);
        }
        Shipment shipment = Shipment.create(
                trackingCode,
                request.productType().trim(),
                request.originName().trim(),
                request.destinationName().trim(),
                toPolicy(request.monitoringPolicy()),
                toRoute(request.monitoringPolicy()),
                Instant.now()
        );
        repository.save(shipment);
        eventPublisher.publishEvent(ShipmentChanged.from(ShipmentEventType.SHIPMENT_CREATED, shipment));
        return ShipmentMapper.toResponse(shipment);
    }

    @Transactional(readOnly = true)
    public ShipmentResponse get(UUID id) {
        return ShipmentMapper.toResponse(find(id));
    }

    @Transactional(readOnly = true)
    public Page<ShipmentResponse> list(ShipmentStatus status, String deviceId, Pageable pageable) {
        Page<Shipment> result;
        if (status != null && deviceId != null && !deviceId.isBlank()) {
            result = repository.findByStatusAndDeviceId(status, deviceId.trim(), pageable);
        } else if (status != null) {
            result = repository.findByStatus(status, pageable);
        } else if (deviceId != null && !deviceId.isBlank()) {
            result = repository.findByDeviceId(deviceId.trim(), pageable);
        } else {
            result = repository.findAll(pageable);
        }
        return result.map(ShipmentMapper::toResponse);
    }

    @Transactional
    public ShipmentResponse assignDevice(UUID id, String deviceId) {
        Shipment shipment = find(id);
        String normalizedDeviceId = deviceId.trim();
        if (repository.existsByDeviceIdAndStatusInAndIdNot(normalizedDeviceId, ACTIVE_DEVICE_STATUSES, id)) {
            throw new ConflictException("Device is assigned to another active shipment: " + normalizedDeviceId);
        }
        shipment.assignDevice(normalizedDeviceId, Instant.now());
        eventPublisher.publishEvent(ShipmentChanged.from(ShipmentEventType.SHIPMENT_DEVICE_ASSIGNED, shipment));
        return ShipmentMapper.toResponse(shipment);
    }

    @Transactional
    public ShipmentResponse updatePolicy(UUID id, MonitoringPolicyRequest request) {
        Shipment shipment = find(id);
        shipment.updateMonitoringPolicy(toPolicy(request), toRoute(request), Instant.now());
        eventPublisher.publishEvent(ShipmentChanged.from(
                ShipmentEventType.SHIPMENT_MONITORING_POLICY_UPDATED, shipment));
        return ShipmentMapper.toResponse(shipment);
    }

    @Transactional
    public ShipmentResponse transition(UUID id, ShipmentEventType eventType) {
        Shipment shipment = find(id);
        Instant now = Instant.now();
        switch (eventType) {
            case SHIPMENT_STARTED -> shipment.start(now);
            case SHIPMENT_DELIVERED -> shipment.deliver(now);
            case SHIPMENT_CANCELLED -> shipment.cancel(now);
            case SHIPMENT_QUARANTINED -> shipment.quarantine(now);
            default -> throw new IllegalArgumentException("Unsupported transition: " + eventType);
        }
        eventPublisher.publishEvent(ShipmentChanged.from(eventType, shipment));
        return ShipmentMapper.toResponse(shipment);
    }

    private Shipment find(UUID id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Shipment not found: " + id));
    }

    private MonitoringPolicy toPolicy(MonitoringPolicyRequest request) {
        return new MonitoringPolicy(
                request.minTemperature(),
                request.maxTemperature(),
                request.minHumidity(),
                request.maxHumidity(),
                request.allowedViolationSeconds(),
                request.expectedTelemetryIntervalSeconds(),
                request.lowBatteryThreshold(),
                request.maxRouteDeviationMeters()
        );
    }

    private java.util.List<RoutePoint> toRoute(MonitoringPolicyRequest request) {
        return request.routePoints().stream()
                .map(point -> new RoutePoint(point.latitude(), point.longitude()))
                .toList();
    }
}

