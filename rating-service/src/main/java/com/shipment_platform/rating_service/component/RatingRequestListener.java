package com.shipment_platform.rating_service.component;

import com.shipment_platform.common_events.ShipmentPlatformTopics;
import com.shipment_platform.kafka.RatingCompleted;
import com.shipment_platform.kafka.RatingFailed;
import com.shipment_platform.kafka.RatingRequested;
import com.shipment_platform.rating_service.enums.City;
import com.shipment_platform.rating_service.record.CityDistance;
import com.shipment_platform.rating_service.service.CityDistanceService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Component
public class RatingRequestListener {
    private static final Logger logger = LoggerFactory.getLogger(RatingRequestListener.class);

    private final CityDistanceService cityDistanceService;
    private final KafkaTemplate<String, String> template;
    private final JsonMapper mapper;


    public RatingRequestListener(CityDistanceService cityDistanceService, KafkaTemplate<String, String> template, JsonMapper mapper) {
        this.cityDistanceService = cityDistanceService;
        this.template = template;
        this.mapper = mapper;
    }

    @KafkaListener(topics = ShipmentPlatformTopics.RATING_REQUESTED)
    public void onRequested(String payload) throws Exception {
        RatingRequested requested = mapper.readValue(payload, RatingRequested.class);
        logger.info("Rating Shipment {}", requested.shipmentId());

        try {
           City origin =  City.valueOf(requested.origin().trim().toUpperCase());
           City destination  = City.valueOf(requested.destination().trim().toUpperCase());
           BigDecimal distance  = cityDistanceService.getDistance(origin, destination);
           BigDecimal rate  = distance.multiply(requested.weight()).multiply(BigDecimal.valueOf(0.5));
           var done = new RatingCompleted(UUID.randomUUID(), requested.shipmentId(), rate, Instant.now(), 1);
           send(ShipmentPlatformTopics.RATING_COMPLETED, requested.shipmentId(), mapper.writeValueAsString(done));
        }catch (Exception ex) {
            var failed = new RatingFailed(UUID.randomUUID(), requested.shipmentId(), ex.getMessage(), Instant.now(), 1);
            send(ShipmentPlatformTopics.RATING_FAILED, requested.shipmentId(), mapper.writeValueAsString(failed));
        }
    }

    private void send(String topic, UUID shipmentId, String body) throws Exception {
        template.send(topic, shipmentId.toString(), body).get(10, TimeUnit.SECONDS);
    }
}
