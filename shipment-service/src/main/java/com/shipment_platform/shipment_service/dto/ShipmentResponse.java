package com.shipment_platform.shipment_service.dto;

import com.shipment_platform.common_events.ShipmentPlatformStatus;
import com.shipment_platform.shipment_service.domain.Shipment;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record ShipmentResponse(UUID id,
                               String reference,
                               String origin,
                               String destination,
                               BigDecimal weight,
                               ShipmentPlatformStatus status,
                               BigDecimal price,
                               Instant createdAt,
                               Instant updatedAt) {
public static ShipmentResponse from(Shipment shipment){
    return new ShipmentResponse(shipment.getId(), shipment.getReference(),
            shipment.getOrigin(), shipment.getDestination(), shipment.getWeight(),
            ShipmentPlatformStatus.of(shipment.getStatus()) ,shipment.getRate(), shipment.getCreatedAt(),
            shipment.getUpdatedAt());
}


}
