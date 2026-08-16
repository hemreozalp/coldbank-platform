package com.coldchain.shipment.api;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CreateShipmentRequest(
        @NotBlank @Pattern(regexp = "[A-Z0-9-]{4,40}") String trackingCode,
        @NotBlank @Size(max = 100) String productType,
        @NotBlank @Size(max = 200) String originName,
        @NotBlank @Size(max = 200) String destinationName,
        @NotNull @Valid MonitoringPolicyRequest monitoringPolicy
) {
}

