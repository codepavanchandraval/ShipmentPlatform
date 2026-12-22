package com.shipment_platform.shipment_service.domain;

import com.shipment_platform.common_events.ShipmentPlatformStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "shipment")
public class Shipment {

   @Id
   private UUID id;

   @Column(nullable = false, unique = true)
   private String reference;

   @Column(nullable = false)
   private String origin;

   @Column(nullable = false)
   private String destination;

   @Column(nullable = false)
   private BigDecimal weight;

   @Column
   private BigDecimal rate;

   @Column(nullable = false)
   private String status;

   @Column(name = "created_at", nullable = false)
   private Instant createdAt;

   @Column(name = "updated_at", nullable = false)
   private Instant updatedAt;

   protected Shipment() {}

   public static Shipment from (String reference, String origin, String destination, BigDecimal weight){
      Shipment shipment = new Shipment();
      shipment.id = UUID.randomUUID();
      shipment.reference = reference;
      shipment.origin = origin;
      shipment.destination = destination;
      shipment.weight = weight;
      shipment.createdAt = Instant.now();
      return shipment;
   }

   public UUID getId() {return id;};
   public String getReference() {return reference;};
   public String getOrigin() {return origin;};
   public String getDestination() {return destination;}
   public BigDecimal getWeight() {return weight;}
   public BigDecimal getRate() {return rate;}
   public String getStatus() {return status;}
   public Instant getCreatedAt() {return createdAt;}
   public Instant getUpdatedAt() {return updatedAt;}

   public void markRatingPending(){
      this.status = ShipmentPlatformStatus.RATING_PENDING.name();
   }
   public void updateRate(BigDecimal rate) { this.rate = rate; }
   public void markRatingCompleted() {
      this.status = ShipmentPlatformStatus.RATED.name();
      this.updatedAt = Instant.now();
   }
   public void markRatingFailed() {
      this.status = ShipmentPlatformStatus.RATING_FAILED.name();
      this.updatedAt = Instant.now();
   }


}
