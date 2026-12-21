package com.shipment_platform.common_events;

public enum ShipmentPlatformStatus {
    CREATED,
    RATING_PENDING,
    RATED,
    RATING_FAILED;

    public boolean isTerminal() {
        return this == RATED || this == RATING_FAILED;
    }
}

