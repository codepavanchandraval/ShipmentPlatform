package com.shipment_platform.shipment_service.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record ShipmentRequest(
        @NotBlank @Size(max = 100) String reference,
        @NotBlank @Size(max = 100) String origin,
        @NotBlank @Size(max = 100) String destination,
        @NotBlank @DecimalMin(value = "0.01") BigDecimal weight
) {}

