package com.coldchain.history.api;

import com.coldchain.history.domain.TelemetryReading;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record TelemetryReadingResponse(
        UUID readingId,
        UUID shipmentId,
        String deviceId,
        BigDecimal temperature,
        BigDecimal humidity,
        BigDecimal latitude,
        BigDecimal longitude,
        BigDecimal batteryLevel,
        boolean doorOpen,
        Instant recordedAt,
        Instant receivedAt
) {
    public static TelemetryReadingResponse from(TelemetryReading reading) {
        return new TelemetryReadingResponse(
                reading.getReadingId(), reading.getShipmentId(), reading.getDeviceId(),
                reading.getTemperature(), reading.getHumidity(), reading.getLatitude(),
                reading.getLongitude(), reading.getBatteryLevel(), reading.isDoorOpen(),
                reading.getRecordedAt(), reading.getReceivedAt()
        );
    }
}
