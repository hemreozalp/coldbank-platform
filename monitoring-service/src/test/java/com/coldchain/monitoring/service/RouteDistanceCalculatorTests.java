package com.coldchain.monitoring.service;

import com.coldchain.monitoring.model.RoutePoint;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class RouteDistanceCalculatorTests {

    private final RouteDistanceCalculator calculator = new RouteDistanceCalculator();
    private final List<RoutePoint> route = List.of(
            point("41.0000", "29.0000"),
            point("41.0000", "29.1000")
    );

    @Test
    void pointOnSegmentHasNearlyZeroDistance() {
        double distance = calculator.distanceMeters(
                decimal("41.0000"), decimal("29.0500"), route).orElseThrow();
        assertThat(distance).isLessThan(1.0);
    }

    @Test
    void distancePastSegmentEndUsesEndpoint() {
        double distance = calculator.distanceMeters(
                decimal("41.0000"), decimal("29.1100"), route).orElseThrow();
        assertThat(distance).isBetween(830.0, 850.0);
    }

    @Test
    void pointOutsideRouteReturnsPerpendicularDistance() {
        double distance = calculator.distanceMeters(
                decimal("41.0100"), decimal("29.0500"), route).orElseThrow();
        assertThat(distance).isBetween(1_100.0, 1_120.0);
    }

    @Test
    void missingRouteDoesNotProduceDistance() {
        assertThat(calculator.distanceMeters(
                decimal("41"), decimal("29"), List.of())).isEmpty();
    }

    private RoutePoint point(String latitude, String longitude) {
        return new RoutePoint(decimal(latitude), decimal(longitude));
    }

    private BigDecimal decimal(String value) {
        return new BigDecimal(value);
    }
}
