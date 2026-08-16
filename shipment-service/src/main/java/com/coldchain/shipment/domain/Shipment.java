package com.coldchain.shipment.domain;

import com.coldchain.shipment.error.ConflictException;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "shipments")
public class Shipment {

    @Id
    private UUID id;

    @Column(name = "tracking_code", nullable = false, unique = true, length = 40)
    private String trackingCode;

    @Column(name = "product_type", nullable = false, length = 100)
    private String productType;

    @Column(name = "origin_name", nullable = false, length = 200)
    private String originName;

    @Column(name = "destination_name", nullable = false, length = 200)
    private String destinationName;

    @Column(name = "device_id", length = 100)
    private String deviceId;

    @Column(name = "min_temperature", nullable = false, precision = 6, scale = 2)
    private BigDecimal minTemperature;

    @Column(name = "max_temperature", nullable = false, precision = 6, scale = 2)
    private BigDecimal maxTemperature;

    @Column(name = "min_humidity", nullable = false, precision = 5, scale = 2)
    private BigDecimal minHumidity;

    @Column(name = "max_humidity", nullable = false, precision = 5, scale = 2)
    private BigDecimal maxHumidity;

    @Column(name = "allowed_violation_seconds", nullable = false)
    private long allowedViolationSeconds;

    @Column(name = "expected_telemetry_interval_seconds", nullable = false)
    private long expectedTelemetryIntervalSeconds;

    @Column(name = "low_battery_threshold", nullable = false)
    private int lowBatteryThreshold;

    @Column(name = "max_route_deviation_meters", nullable = false)
    private int maxRouteDeviationMeters;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 30)
    private ShipmentStatus status;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "shipment_route_points", joinColumns = @JoinColumn(name = "shipment_id"))
    @OrderColumn(name = "sequence_no")
    private List<RoutePoint> routePoints = new ArrayList<>();

    @Version
    @Column(name = "version", nullable = false)
    private long version;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected Shipment() {
    }

    public static Shipment create(String trackingCode, String productType, String originName,
                                  String destinationName, MonitoringPolicy policy,
                                  List<RoutePoint> routePoints, Instant now) {
        Shipment shipment = new Shipment();
        shipment.id = UUID.randomUUID();
        shipment.trackingCode = trackingCode;
        shipment.productType = productType;
        shipment.originName = originName;
        shipment.destinationName = destinationName;
        shipment.applyPolicy(policy);
        shipment.routePoints.addAll(routePoints);
        shipment.status = ShipmentStatus.CREATED;
        shipment.createdAt = now;
        shipment.updatedAt = now;
        return shipment;
    }

    public void assignDevice(String newDeviceId, Instant now) {
        requireStatus(ShipmentStatus.CREATED, ShipmentStatus.READY);
        this.deviceId = newDeviceId;
        this.status = ShipmentStatus.READY;
        this.updatedAt = now;
    }

    public void updateMonitoringPolicy(MonitoringPolicy policy, List<RoutePoint> points, Instant now) {
        requireStatus(ShipmentStatus.CREATED, ShipmentStatus.READY);
        applyPolicy(policy);
        routePoints.clear();
        routePoints.addAll(points);
        this.updatedAt = now;
    }

    public void start(Instant now) {
        requireStatus(ShipmentStatus.READY);
        this.status = ShipmentStatus.IN_TRANSIT;
        this.updatedAt = now;
    }

    public void deliver(Instant now) {
        requireStatus(ShipmentStatus.IN_TRANSIT);
        this.status = ShipmentStatus.DELIVERED;
        this.updatedAt = now;
    }

    public void quarantine(Instant now) {
        requireStatus(ShipmentStatus.IN_TRANSIT);
        this.status = ShipmentStatus.QUARANTINED;
        this.updatedAt = now;
    }

    public void cancel(Instant now) {
        requireStatus(ShipmentStatus.CREATED, ShipmentStatus.READY);
        this.status = ShipmentStatus.CANCELLED;
        this.updatedAt = now;
    }

    private void applyPolicy(MonitoringPolicy policy) {
        this.minTemperature = policy.minTemperature();
        this.maxTemperature = policy.maxTemperature();
        this.minHumidity = policy.minHumidity();
        this.maxHumidity = policy.maxHumidity();
        this.allowedViolationSeconds = policy.allowedViolationSeconds();
        this.expectedTelemetryIntervalSeconds = policy.expectedTelemetryIntervalSeconds();
        this.lowBatteryThreshold = policy.lowBatteryThreshold();
        this.maxRouteDeviationMeters = policy.maxRouteDeviationMeters();
    }

    private void requireStatus(ShipmentStatus... allowed) {
        for (ShipmentStatus candidate : allowed) {
            if (status == candidate) {
                return;
            }
        }
        throw new ConflictException("Operation is not allowed while shipment is " + status);
    }

    public UUID getId() { return id; }
    public String getTrackingCode() { return trackingCode; }
    public String getProductType() { return productType; }
    public String getOriginName() { return originName; }
    public String getDestinationName() { return destinationName; }
    public String getDeviceId() { return deviceId; }
    public BigDecimal getMinTemperature() { return minTemperature; }
    public BigDecimal getMaxTemperature() { return maxTemperature; }
    public BigDecimal getMinHumidity() { return minHumidity; }
    public BigDecimal getMaxHumidity() { return maxHumidity; }
    public long getAllowedViolationSeconds() { return allowedViolationSeconds; }
    public long getExpectedTelemetryIntervalSeconds() { return expectedTelemetryIntervalSeconds; }
    public int getLowBatteryThreshold() { return lowBatteryThreshold; }
    public int getMaxRouteDeviationMeters() { return maxRouteDeviationMeters; }
    public ShipmentStatus getStatus() { return status; }
    public List<RoutePoint> getRoutePoints() { return List.copyOf(routePoints); }
    public long getVersion() { return version; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
}

