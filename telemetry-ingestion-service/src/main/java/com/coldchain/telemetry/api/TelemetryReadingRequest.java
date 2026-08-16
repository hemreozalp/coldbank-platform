package com.coldchain.telemetry.api;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record TelemetryReadingRequest(
        @NotNull UUID readingId,
        @NotNull UUID shipmentId,
        @NotBlank @Pattern(regexp = "[A-Za-z0-9._-]{3,100}") String deviceId,
        @NotNull @DecimalMin("-80.0") @DecimalMax("80.0") BigDecimal temperature,
        @NotNull @DecimalMin("0.0") @DecimalMax("100.0") BigDecimal humidity,
        @NotNull @DecimalMin("-90.0") @DecimalMax("90.0") BigDecimal latitude,
        @NotNull @DecimalMin("-180.0") @DecimalMax("180.0") BigDecimal longitude,
        @NotNull @DecimalMin("0.0") @DecimalMax("100.0") BigDecimal batteryLevel,
        boolean doorOpen,
        @NotNull Instant recordedAt
) {
}

