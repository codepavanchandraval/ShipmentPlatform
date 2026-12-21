package com.shipment_platform.kafka;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record RatingRequested(UUID eventId, UUID shipmentId, String origin, String destination,
                              BigDecimal weightKg, String mode, Instant occurredAt, int version) {}
