package com.coldchain.history.domain;

import com.coldchain.history.event.TelemetryReceivedEvent;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "telemetry_readings")
public class TelemetryReading {

    @Id
    @Column(name = "reading_id")
    private UUID readingId;

    @Column(name = "shipment_id", nullable = false)
    private UUID shipmentId;

    @Column(name = "device_id", nullable = false, length = 100)
    private String deviceId;

    @Column(nullable = false, precision = 8, scale = 3)
    private BigDecimal temperature;

    @Column(nullable = false, precision = 6, scale = 3)
    private BigDecimal humidity;

    @Column(nullable = false, precision = 10, scale = 7)
    private BigDecimal latitude;

    @Column(nullable = false, precision = 10, scale = 7)
    private BigDecimal longitude;

    @Column(name = "battery_level", nullable = false, precision = 6, scale = 3)
    private BigDecimal batteryLevel;

    @Column(name = "door_open", nullable = false)
    private boolean doorOpen;

    @Column(name = "recorded_at", nullable = false)
    private Instant recordedAt;

    @Column(name = "received_at", nullable = false)
    private Instant receivedAt;

    @Column(name = "event_id", nullable = false, unique = true)
    private UUID eventId;

    @Column(name = "persisted_at", nullable = false)
    private Instant persistedAt;

    protected TelemetryReading() {
    }

    public static TelemetryReading from(TelemetryReceivedEvent event, Instant now) {
        var payload = event.payload();
        TelemetryReading reading = new TelemetryReading();
        reading.readingId = payload.readingId();
        reading.shipmentId = payload.shipmentId();
        reading.deviceId = payload.deviceId();
        reading.temperature = payload.temperature();
        reading.humidity = payload.humidity();
        reading.latitude = payload.latitude();
        reading.longitude = payload.longitude();
        reading.batteryLevel = payload.batteryLevel();
        reading.doorOpen = payload.doorOpen();
        reading.recordedAt = payload.recordedAt();
        reading.receivedAt = payload.receivedAt();
        reading.eventId = event.eventId();
        reading.persistedAt = now;
        return reading;
    }

    public UUID getReadingId() { return readingId; }
    public UUID getShipmentId() { return shipmentId; }
    public String getDeviceId() { return deviceId; }
    public BigDecimal getTemperature() { return temperature; }
    public BigDecimal getHumidity() { return humidity; }
    public BigDecimal getLatitude() { return latitude; }
    public BigDecimal getLongitude() { return longitude; }
    public BigDecimal getBatteryLevel() { return batteryLevel; }
    public boolean isDoorOpen() { return doorOpen; }
    public Instant getRecordedAt() { return recordedAt; }
    public Instant getReceivedAt() { return receivedAt; }
    public Instant getPersistedAt() { return persistedAt; }
}
