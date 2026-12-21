package com.shipment_platform.rating_service.service;

import com.shipment_platform.rating_service.enums.City;
import com.shipment_platform.rating_service.record.CityDistance;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

@Service
public class CityDistanceService {
    private final Map<Route, BigDecimal> distanceMap;

    public CityDistanceService (CityDistance properties){
        Map<Route, BigDecimal> configuredDistances = new HashMap<>();

        if(properties.routes() == null || properties.routes().isEmpty()) {
            throw new IllegalStateException("City distance config can not be empty");
        }

        properties.routes().forEach((route, distance) -> {
            String[] cities = route.split("-");
            if(cities.length !=2){
                throw new IllegalStateException(
                        "Invalid route configuration: " + route
                );
            }

            City origin =  parseCity(cities[0], route);
            City destination = parseCity(cities[1], route);

            if (origin == destination) {
                throw new IllegalStateException(
                        "Origin and destination cannot be the same: " + route
                );
            }

            if (distance == null || distance.compareTo(BigDecimal.ZERO) <= 0) {
                throw new IllegalStateException(
                        "Invalid distance for route: " + route
                );
            }

            Route routeKey = Route.of(origin, destination);

            if (configuredDistances.putIfAbsent(routeKey, distance) != null) {
                throw new IllegalStateException(
                        "Duplicate route configuration: " + route
                );
            }
        });

        this.distanceMap = Map.copyOf(configuredDistances);


    }

    private record Route(City origin, City destination) {
        private static Route of(City first, City second) {
            if (first.name().compareTo(second.name()) < 0) {
                return new Route(first, second);
            }
            return new Route(second, first);
        }
    }

    public BigDecimal getDistance(City origin, City destination) {

        validateCities(origin, destination);

        // Same city means zero inter-city distance.
        if (origin == destination) {
            return BigDecimal.ZERO;
        }

        Route route = Route.of(origin, destination);

        BigDecimal distance = distanceMap.get(route);

        if (distance == null) {
            throw new IllegalArgumentException(
                    "Distance not configured for route: "
                            + origin + " -> " + destination
            );
        }

        return distance;
    }

    /**
     * Checks whether a route is configured.
     */
    public boolean isRouteAvailable(City origin, City destination) {

        validateCities(origin, destination);

        if (origin == destination) {
            return true;
        }

        return distanceMap.containsKey(Route.of(origin, destination));
    }

    /**
     * Returns all configured city distances.
     */
    public Map<String, BigDecimal> getAllDistances() {

        Map<String, BigDecimal> result = new HashMap<>();

        distanceMap.forEach((route, distance) ->
                result.put(
                        route.origin() + "-" + route.destination(),
                        distance
                )
        );

        return Map.copyOf(result);
    }

    private void validateCities(City origin, City destination) {

        if (origin == null) {
            throw new IllegalArgumentException(
                    "Origin city cannot be null"
            );
        }

        if (destination == null) {
            throw new IllegalArgumentException(
                    "Destination city cannot be null"
            );
        }
    }

    private City parseCity(String city, String route) {

        try {
            return City.valueOf(city.trim().toUpperCase());
        } catch (IllegalArgumentException exception) {
            throw new IllegalStateException(
                    "Unsupported city in route configuration: " + route,
                    exception
            );
        }
    }
}
