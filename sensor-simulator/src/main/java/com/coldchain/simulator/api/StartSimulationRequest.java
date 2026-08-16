package com.coldchain.simulator.api;

import com.coldchain.simulator.domain.SimulationScenario;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

import java.util.UUID;

public record StartSimulationRequest(
        @NotNull UUID shipmentId,
        @NotBlank @Pattern(regexp = "[A-Za-z0-9._-]{3,100}") String deviceId,
        @NotNull SimulationScenario scenario,
        @Min(100) @Max(60_000) long intervalMillis,
        @Min(1) @Max(3_600) long durationSeconds,
        long seed
) {
}

