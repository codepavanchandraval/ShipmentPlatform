package com.shipment_platform.kafka;

import java.time.Instant;
import java.util.UUID;

public record RatingFailed(UUID eventId, UUID shipmentId, String reason,
                           Instant occurredAt, int version) {
}
