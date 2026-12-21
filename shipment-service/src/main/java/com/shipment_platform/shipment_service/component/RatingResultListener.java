package com.shipment_platform.shipment_service.component;

import com.shipment_platform.common_events.ShipmentPlatformStatus;
import com.shipment_platform.common_events.ShipmentPlatformTopics;
import com.shipment_platform.kafka.RatingCompleted;
import com.shipment_platform.kafka.RatingFailed;
import com.shipment_platform.shipment_service.domain.Shipment;
import com.shipment_platform.shipment_service.repo.ShipmentRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.json.JsonMapper;

import java.util.Optional;

@Component
public class RatingResultListener {

    private static final Logger log = LoggerFactory.getLogger(RatingResultListener.class);
    private final ShipmentRepository shipmentRepository;
    private final JsonMapper mapper;

    public RatingResultListener(ShipmentRepository shipmentRepository, JsonMapper mapper) {
        this.shipmentRepository = shipmentRepository;
        this.mapper = mapper;
    }

    @KafkaListener(topics = ShipmentPlatformTopics.RATING_COMPLETED)
    @Transactional
    public void ratingCompleted(String payload) {
        RatingCompleted completed = mapper.readValue(payload, RatingCompleted.class);

        Optional<Shipment> shipment =  shipmentRepository.findById(completed.shipmentId());
        if(shipment.isPresent()) {
            Shipment entity = shipment.get();
            if(ShipmentPlatformStatus.RATED.name().equals(entity.getStatus())) {
                log.warn("Duplicate or multiple Rated event came for shipment {}", completed.shipmentId());
            }else{
              entity.markRatingCompleted();
              entity.updateRate(completed.price());
            }
        } else {
          log.warn("Rating received for unknown shipment {}", completed.shipmentId());
        }
    }


    @KafkaListener(topics = ShipmentPlatformTopics.RATING_FAILED)
    @Transactional
    public void ratingFailed(String payload) {
        RatingFailed failed  = mapper.readValue(payload, RatingFailed.class);
        Optional<Shipment> shipment =  shipmentRepository.findById(failed.shipmentId());
        shipment.ifPresent(Shipment::markRatingFailed);
    }
}
