package com.shipment_platform.common_events;

public enum ShipmentPlatformStatus {
    CREATED,
    RATING_PENDING,
    RATED,
    RATING_FAILED;

    public boolean isTerminal() {
        return this == RATED || this == RATING_FAILED;
    }

    public static ShipmentPlatformStatus of (String status){
        if(CREATED.name().equals(status)) {return CREATED;}
        else if(RATING_PENDING.name().equals(status)) {return RATING_PENDING;}
        else if(RATED.name().equals(status)) {return RATED;}
        else if(RATING_FAILED.name().equals(status)) {return RATING_FAILED;}
        return null;
    }
}

