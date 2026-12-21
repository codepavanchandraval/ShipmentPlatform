package com.shipment_platform.shipment_service.domain;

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

   @Column(nullable = false)
   private String status;

   @Column(name = "created_at", nullable = false)
   private Instant createdAt;

   @Column(name = "updated_at", nullable = false)
   private Instant updatedAt;

   protected Shipment() {}
}
