package com.coldchain.simulator.api;

import com.coldchain.simulator.domain.SimulationScenario;
import com.coldchain.simulator.domain.SimulationStatus;

import java.time.Instant;
import java.util.UUID;

public record SimulationResponse(
        UUID simulationId,
        UUID shipmentId,
        String deviceId,
        SimulationScenario scenario,
        SimulationStatus status,
        long emittedReadings,
        Instant startedAt,
        Instant expectedEndAt,
        String failureReason
) {
}

