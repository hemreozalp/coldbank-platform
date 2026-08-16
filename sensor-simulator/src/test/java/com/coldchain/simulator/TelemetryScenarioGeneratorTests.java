package com.coldchain.simulator;

import com.coldchain.simulator.api.StartSimulationRequest;
import com.coldchain.simulator.domain.SimulationScenario;
import com.coldchain.simulator.service.TelemetryScenarioGenerator;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class TelemetryScenarioGeneratorTests {

    private final TelemetryScenarioGenerator generator = new TelemetryScenarioGenerator();
    private final Instant recordedAt = Instant.parse("2026-08-15T12:00:00Z");

    @Test
    void normalScenarioStaysInsideExpectedRange() {
        var reading = generator.generate(request(SimulationScenario.NORMAL), 50, 100, recordedAt);

        assertThat(reading.temperature()).isBetween(new java.math.BigDecimal("4.50"), new java.math.BigDecimal("5.50"));
        assertThat(reading.humidity()).isBetween(new java.math.BigDecimal("48.00"), new java.math.BigDecimal("52.00"));
    }

    @Test
    void temperatureScenarioProducesViolationAfterQuarterOfJourney() {
        var reading = generator.generate(request(SimulationScenario.TEMPERATURE_VIOLATION), 50, 100, recordedAt);

        assertThat(reading.temperature()).isGreaterThan(new java.math.BigDecimal("8.00"));
    }

    @Test
    void humidityScenarioProducesViolationAfterQuarterOfJourney() {
        var reading = generator.generate(request(SimulationScenario.HUMIDITY_VIOLATION), 50, 100, recordedAt);

        assertThat(reading.humidity()).isGreaterThan(new java.math.BigDecimal("70.00"));
    }

    @Test
    void sameSeedAndIndexProduceSameMeasurements() {
        var first = generator.generate(request(SimulationScenario.NORMAL), 25, 100, recordedAt);
        var second = generator.generate(request(SimulationScenario.NORMAL), 25, 100, recordedAt);

        assertThat(first.temperature()).isEqualByComparingTo(second.temperature());
        assertThat(first.humidity()).isEqualByComparingTo(second.humidity());
        assertThat(first.latitude()).isEqualByComparingTo(second.latitude());
        assertThat(first.longitude()).isEqualByComparingTo(second.longitude());
    }

    @Test
    void lowBatteryScenarioDropsBelowThreshold() {
        var reading = generator.generate(request(SimulationScenario.LOW_BATTERY), 80, 100, recordedAt);
        assertThat(reading.batteryLevel()).isLessThan(new java.math.BigDecimal("20"));
    }

    @Test
    void doorOpenedScenarioOpensDoorDuringViolationPeriod() {
        var reading = generator.generate(request(SimulationScenario.DOOR_OPENED), 80, 100, recordedAt);
        assertThat(reading.doorOpen()).isTrue();
    }

    @Test
    void routeDeviationMovesReadingAwayFromNormalRoute() {
        var normal = generator.generate(request(SimulationScenario.NORMAL), 80, 100, recordedAt);
        var deviated = generator.generate(request(SimulationScenario.ROUTE_DEVIATION), 80, 100, recordedAt);
        assertThat(deviated.latitude().subtract(normal.latitude())).isEqualByComparingTo("0.1");
    }

    private StartSimulationRequest request(SimulationScenario scenario) {
        return new StartSimulationRequest(UUID.randomUUID(), "SENSOR-1", scenario, 1_000, 100, 42);
    }
}
