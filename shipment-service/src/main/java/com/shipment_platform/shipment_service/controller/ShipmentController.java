package com.shipment_platform.shipment_service.controller;

import com.shipment_platform.shipment_service.domain.Shipment;
import com.shipment_platform.shipment_service.dto.ShipmentRequest;
import com.shipment_platform.shipment_service.dto.ShipmentResponse;
import com.shipment_platform.shipment_service.service.ShipmentService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@RestController
@RequestMapping("/shipment")
public class ShipmentController {

    private final ShipmentService service;

    public ShipmentController(ShipmentService service) {
        this.service = service;
    }

    @PostMapping
    @PreAuthorize("hasAuthority('SCOPE_shipment.write')")
    public ResponseEntity<ShipmentResponse> create(
            @RequestBody ShipmentRequest request) {
        ShipmentResponse response = service.create(request);
        URI location = URI.create("/shipment/" + response.id());
        return ResponseEntity.accepted().location(location).body(response);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('SCOPE_shipment.read')")
    public ResponseEntity<ShipmentResponse> get(@PathVariable("id") UUID id) {
        Optional<Shipment> response = service.findById(id);
        return response.map(shipment ->
                        ResponseEntity.ok(ShipmentResponse.from(shipment)))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping
    @PreAuthorize("hasAuthority('SCOPE_shipment.read')")
    public List<ShipmentResponse> list(@RequestParam(name="page", defaultValue = "0") int page,
                                       @RequestParam(name="size", defaultValue = "20") int size) {
        return service.list(page, size).stream().map(ShipmentResponse::from).toList();
    }
}