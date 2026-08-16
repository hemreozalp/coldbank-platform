package com.coldchain.simulator.service;

import com.coldchain.simulator.api.StartSimulationRequest;
import com.coldchain.simulator.client.TelemetryReading;
import com.coldchain.simulator.domain.SimulationScenario;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.Random;
import java.util.UUID;

@Component
public class TelemetryScenarioGenerator {

    private static final double ISTANBUL_LATITUDE = 41.015137;
    private static final double ISTANBUL_LONGITUDE = 28.979530;
    private static final double ANKARA_LATITUDE = 39.933365;
    private static final double ANKARA_LONGITUDE = 32.859741;

    public TelemetryReading generate(StartSimulationRequest request, long index, long totalReadings, Instant recordedAt) {
        Random random = new Random(request.seed() + index);
        double progress = Math.min(1.0, index / (double) Math.max(1, totalReadings - 1));
        boolean violationPeriod = progress >= 0.25;

        double temperature = 5.0 + (random.nextDouble() - 0.5) * 0.8;
        double humidity = 50.0 + (random.nextDouble() - 0.5) * 4.0;
        if (request.scenario() == SimulationScenario.TEMPERATURE_VIOLATION && violationPeriod) {
            temperature = 10.5 + random.nextDouble();
        }
        if (request.scenario() == SimulationScenario.HUMIDITY_VIOLATION && violationPeriod) {
            humidity = 84.0 + random.nextDouble() * 3.0;
        }

        double latitude = ISTANBUL_LATITUDE + (ANKARA_LATITUDE - ISTANBUL_LATITUDE) * progress;
        double longitude = ISTANBUL_LONGITUDE + (ANKARA_LONGITUDE - ISTANBUL_LONGITUDE) * progress;
        double battery = Math.max(5.0, 100.0 - index * 0.2);
        boolean doorOpen = false;
        if (request.scenario() == SimulationScenario.LOW_BATTERY && violationPeriod) {
            battery = Math.max(1.0, 12.0 - progress * 4.0);
        }
        if (request.scenario() == SimulationScenario.DOOR_OPENED && violationPeriod) {
            doorOpen = true;
        }
        if (request.scenario() == SimulationScenario.ROUTE_DEVIATION && violationPeriod) {
            latitude += 0.1;
        }

        return new TelemetryReading(
                UUID.randomUUID(),
                request.shipmentId(),
                request.deviceId(),
                decimal(temperature),
                decimal(humidity),
                coordinate(latitude),
                coordinate(longitude),
                decimal(battery),
                doorOpen,
                recordedAt
        );
    }

    private BigDecimal decimal(double value) {
        return BigDecimal.valueOf(value).setScale(2, RoundingMode.HALF_UP);
    }

    private BigDecimal coordinate(double value) {
        return BigDecimal.valueOf(value).setScale(6, RoundingMode.HALF_UP);
    }
}
