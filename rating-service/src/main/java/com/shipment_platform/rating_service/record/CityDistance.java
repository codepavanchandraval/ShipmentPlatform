package com.shipment_platform.rating_service.record;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.math.BigDecimal;
import java.util.Map;


@ConfigurationProperties(prefix = "city.distance")
public record CityDistance(Map<String, BigDecimal> routes) {
}
