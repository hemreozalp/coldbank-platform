package com.coldchain.monitoring.service;

import com.coldchain.monitoring.model.RoutePoint;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;
import java.util.OptionalDouble;

@Component
public class RouteDistanceCalculator {

    private static final double EARTH_RADIUS_METERS = 6_371_000.0;

    public OptionalDouble distanceMeters(
            BigDecimal latitude, BigDecimal longitude, List<RoutePoint> route
    ) {
        if (route == null || route.isEmpty()) {
            return OptionalDouble.empty();
        }
        double pointLatitude = Math.toRadians(latitude.doubleValue());
        double pointLongitude = Math.toRadians(longitude.doubleValue());
        if (route.size() == 1) {
            return OptionalDouble.of(distanceToPoint(pointLatitude, pointLongitude, route.getFirst()));
        }

        double minimum = Double.MAX_VALUE;
        for (int index = 0; index < route.size() - 1; index++) {
            minimum = Math.min(minimum, distanceToSegment(
                    pointLatitude, pointLongitude, route.get(index), route.get(index + 1)));
        }
        return OptionalDouble.of(minimum);
    }

    private double distanceToSegment(
            double pointLatitude, double pointLongitude, RoutePoint start, RoutePoint end
    ) {
        Point startPoint = project(pointLatitude, pointLongitude, start);
        Point endPoint = project(pointLatitude, pointLongitude, end);
        double dx = endPoint.x() - startPoint.x();
        double dy = endPoint.y() - startPoint.y();
        double lengthSquared = dx * dx + dy * dy;
        if (lengthSquared == 0) {
            return Math.hypot(startPoint.x(), startPoint.y());
        }
        double projection = -(startPoint.x() * dx + startPoint.y() * dy) / lengthSquared;
        double bounded = Math.max(0, Math.min(1, projection));
        double nearestX = startPoint.x() + bounded * dx;
        double nearestY = startPoint.y() + bounded * dy;
        return Math.hypot(nearestX, nearestY);
    }

    private double distanceToPoint(double latitude, double longitude, RoutePoint routePoint) {
        Point point = project(latitude, longitude, routePoint);
        return Math.hypot(point.x(), point.y());
    }

    private Point project(double originLatitude, double originLongitude, RoutePoint routePoint) {
        double latitude = Math.toRadians(routePoint.latitude().doubleValue());
        double longitude = Math.toRadians(routePoint.longitude().doubleValue());
        double x = (longitude - originLongitude) * Math.cos((latitude + originLatitude) / 2)
                * EARTH_RADIUS_METERS;
        double y = (latitude - originLatitude) * EARTH_RADIUS_METERS;
        return new Point(x, y);
    }

    private record Point(double x, double y) {
    }
}
