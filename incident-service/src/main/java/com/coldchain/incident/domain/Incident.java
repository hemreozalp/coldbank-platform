package com.coldchain.incident.domain;

import com.coldchain.incident.error.ConflictException;
import com.coldchain.incident.event.ViolationPayload;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "incidents")
public class Incident {

    @Id
    private UUID id;

    @Column(name = "violation_id", nullable = false, unique = true)
    private UUID violationId;

    @Column(name = "shipment_id", nullable = false)
    private UUID shipmentId;

    @Column(name = "device_id", nullable = false, length = 100)
    private String deviceId;

    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false, length = 50)
    private IncidentType type;

    @Enumerated(EnumType.STRING)
    @Column(name = "severity", nullable = false, length = 20)
    private IncidentSeverity severity;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private IncidentStatus status;

    @Column(name = "source_event_id", nullable = false, unique = true)
    private UUID sourceEventId;

    @Column(name = "recovery_event_id", unique = true)
    private UUID recoveryEventId;

    @Column(name = "observed_value", precision = 12, scale = 4)
    private BigDecimal observedValue;

    @Column(name = "minimum_allowed", precision = 12, scale = 4)
    private BigDecimal minimumAllowed;

    @Column(name = "maximum_allowed", precision = 12, scale = 4)
    private BigDecimal maximumAllowed;

    @Column(name = "started_at", nullable = false)
    private Instant startedAt;

    @Column(name = "detected_at", nullable = false)
    private Instant detectedAt;

    @Column(name = "recovered_at")
    private Instant recoveredAt;

    @Column(name = "acknowledged_at")
    private Instant acknowledgedAt;

    @Column(name = "resolved_at")
    private Instant resolvedAt;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @Version
    @Column(name = "version", nullable = false)
    private long version;

    protected Incident() {
    }

    public static Incident from(UUID sourceEventId, ViolationPayload payload, Instant now) {
        Incident incident = new Incident();
        incident.id = UUID.randomUUID();
        incident.violationId = payload.violationId();
        incident.shipmentId = payload.shipmentId();
        incident.deviceId = payload.deviceId();
        incident.type = payload.type();
        incident.severity = payload.severity();
        incident.status = IncidentStatus.OPEN;
        incident.sourceEventId = sourceEventId;
        incident.observedValue = payload.observedValue();
        incident.minimumAllowed = payload.minimumAllowed();
        incident.maximumAllowed = payload.maximumAllowed();
        incident.startedAt = payload.startedAt();
        incident.detectedAt = payload.detectedAt() == null ? now : payload.detectedAt();
        incident.createdAt = now;
        incident.updatedAt = now;
        return incident;
    }

    public void recover(UUID eventId, Instant recoveredAt, Instant now) {
        this.recoveryEventId = eventId;
        this.recoveredAt = recoveredAt == null ? now : recoveredAt;
        this.updatedAt = now;
    }

    public void acknowledge(Instant now) {
        if (status != IncidentStatus.OPEN) {
            throw new ConflictException("Only an OPEN incident can be acknowledged");
        }
        status = IncidentStatus.ACKNOWLEDGED;
        acknowledgedAt = now;
        updatedAt = now;
    }

    public void resolve(Instant now) {
        if (status != IncidentStatus.ACKNOWLEDGED) {
            throw new ConflictException("Only an ACKNOWLEDGED incident can be resolved");
        }
        status = IncidentStatus.RESOLVED;
        resolvedAt = now;
        updatedAt = now;
    }

    public UUID getId() { return id; }
    public UUID getViolationId() { return violationId; }
    public UUID getShipmentId() { return shipmentId; }
    public String getDeviceId() { return deviceId; }
    public IncidentType getType() { return type; }
    public IncidentSeverity getSeverity() { return severity; }
    public IncidentStatus getStatus() { return status; }
    public UUID getSourceEventId() { return sourceEventId; }
    public BigDecimal getObservedValue() { return observedValue; }
    public BigDecimal getMinimumAllowed() { return minimumAllowed; }
    public BigDecimal getMaximumAllowed() { return maximumAllowed; }
    public Instant getStartedAt() { return startedAt; }
    public Instant getDetectedAt() { return detectedAt; }
    public Instant getRecoveredAt() { return recoveredAt; }
    public Instant getAcknowledgedAt() { return acknowledgedAt; }
    public Instant getResolvedAt() { return resolvedAt; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
    public long getVersion() { return version; }
}
