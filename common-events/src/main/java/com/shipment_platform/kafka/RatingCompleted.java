package com.shipment_platform.kafka;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record RatingCompleted(UUID eventId, UUID shipmentId, BigDecimal price,
                              Instant occurredAt, int version) {
}
