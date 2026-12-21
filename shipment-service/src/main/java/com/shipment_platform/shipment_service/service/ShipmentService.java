package com.shipment_platform.shipment_service.service;

import com.shipment_platform.common_events.ShipmentPlatformStatus;
import com.shipment_platform.common_events.ShipmentPlatformTopics;
import com.shipment_platform.kafka.RatingRequested;
import com.shipment_platform.shipment_service.domain.OutboxEvent;
import com.shipment_platform.shipment_service.domain.Shipment;
import com.shipment_platform.shipment_service.dto.ShipmentRequest;
import com.shipment_platform.shipment_service.dto.ShipmentResponse;
import com.shipment_platform.shipment_service.repo.OutboxRepository;
import com.shipment_platform.shipment_service.repo.ShipmentRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.json.JsonMapper;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class ShipmentService {

    private final ShipmentRepository shipmentRepository;
    private final OutboxRepository outboxRepository;
    private final JsonMapper jsonMapper;

   public ShipmentService(ShipmentRepository shipmentRepository, OutboxRepository outboxRepository, JsonMapper jsonMapper){
       this.shipmentRepository = shipmentRepository;
       this.outboxRepository = outboxRepository;
       this.jsonMapper = jsonMapper;
   }

   @Transactional(readOnly = true)
   public Optional<Shipment> findById(UUID id){
       return shipmentRepository.findById(id);
   }

   @Transactional(readOnly = true)
   public Optional<Shipment> findByReference(String reference){
       return shipmentRepository.findByReference(reference);
   }

   @Transactional(readOnly = true)
   public List<Shipment> list(int page, int size){
       int safeSize = Math.clamp(size, 1, 100);
       return shipmentRepository.findAll(
               PageRequest.of(Math.max(page, 0), safeSize,
                       Sort.by("createdAt").descending())).getContent();
   }

   @Transactional
   public ShipmentResponse create(ShipmentRequest request){
       Optional<Shipment> existing = shipmentRepository.findByReference(request.reference());
       if(existing.isPresent()){
           return ShipmentResponse.from(existing.get());
       }

       Shipment shipment = Shipment.from(request.reference(), request.origin(), request.destination(), request.weight());
       shipment.markRatingPending();
       shipmentRepository.save(shipment);

       UUID eventId = UUID.randomUUID();
       RatingRequested event =  new RatingRequested(eventId, shipment.getId(), shipment.getOrigin(), shipment.getDestination(),
               shipment.getWeight(), Instant.now(), 1);

       outboxRepository.save(OutboxEvent.of(eventId, shipment.getId(),
               ShipmentPlatformTopics.RATING_REQUESTED, shipment.getId().toString(), jsonMapper.writeValueAsString(event)));

       return ShipmentResponse.from(shipment);
   }
}
