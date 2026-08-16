package com.coldchain.shipment.api;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record AssignDeviceRequest(
        @NotBlank @Pattern(regexp = "[A-Za-z0-9._-]{3,100}") String deviceId
) {
}

