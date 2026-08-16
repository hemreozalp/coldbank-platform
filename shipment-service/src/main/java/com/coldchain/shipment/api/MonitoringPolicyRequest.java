package com.coldchain.shipment.api;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.util.List;

public record MonitoringPolicyRequest(
        @NotNull @DecimalMin("-80.0") @DecimalMax("80.0") BigDecimal minTemperature,
        @NotNull @DecimalMin("-80.0") @DecimalMax("80.0") BigDecimal maxTemperature,
        @NotNull @DecimalMin("0.0") @DecimalMax("100.0") BigDecimal minHumidity,
        @NotNull @DecimalMin("0.0") @DecimalMax("100.0") BigDecimal maxHumidity,
        @Min(1) @Max(86_400) long allowedViolationSeconds,
        @Min(1) @Max(3_600) long expectedTelemetryIntervalSeconds,
        @Min(1) @Max(100) int lowBatteryThreshold,
        @Min(1) @Max(100_000) int maxRouteDeviationMeters,
        @NotEmpty @Size(min = 2, max = 500) List<@Valid RoutePointRequest> routePoints
) {
}

