package com.shipment_platform.shipment_service.repo;

import com.shipment_platform.shipment_service.domain.Shipment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface ShipmentRepository extends JpaRepository<Shipment, UUID> {

    Optional<Shipment> findByReference(String reference);
}
