package com.flockfreight.platform.controller;

import com.flockfreight.platform.domain.Shipment;
import com.flockfreight.platform.domain.enums.ShipmentStatus;
import com.flockfreight.platform.dto.request.CreateShipmentRequest;
import com.flockfreight.platform.dto.response.PagedResponse;
import com.flockfreight.platform.dto.response.ShipmentResponse;
import com.flockfreight.platform.mapper.ShipmentMapper;
import com.flockfreight.platform.service.ShipmentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

/**
 * REST controller for shipment management.
 * Versioned under /api/v1 — new versions add a new controller rather than modifying this one.
 */
@RestController
@RequestMapping("/api/v1/shipments")
@RequiredArgsConstructor
public class ShipmentController {

    private final ShipmentService shipmentService;
    private final ShipmentMapper shipmentMapper;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ShipmentResponse create(@Valid @RequestBody CreateShipmentRequest request) {
        Shipment shipment = shipmentService.create(request);
        return shipmentMapper.toResponse(shipment);
    }

    @GetMapping("/{id}")
    public ShipmentResponse getById(@PathVariable UUID id) {
        return shipmentMapper.toResponse(shipmentService.findById(id));
    }

    @GetMapping("/reference/{referenceNumber}")
    public ShipmentResponse getByReferenceNumber(@PathVariable String referenceNumber) {
        return shipmentMapper.toResponse(shipmentService.findByReferenceNumber(referenceNumber));
    }

    @GetMapping
    public PagedResponse<ShipmentResponse> list(
            @RequestParam(required = false) ShipmentStatus status,
            @RequestParam(required = false) UUID shipperId,
            @PageableDefault(size = 20, sort = "createdAt") Pageable pageable) {

        Page<Shipment> page;
        if (status != null) {
            page = shipmentService.findByStatus(status, pageable);
        } else if (shipperId != null) {
            page = shipmentService.findByShipper(shipperId, pageable);
        } else {
            page = shipmentService.findAll(pageable);
        }

        return PagedResponse.<ShipmentResponse>builder()
                .content(shipmentMapper.toResponseList(page.getContent()))
                .page(page.getNumber())
                .size(page.getSize())
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .last(page.isLast())
                .build();
    }

    @PatchMapping("/{id}/status")
    public ShipmentResponse updateStatus(
            @PathVariable UUID id,
            @RequestParam ShipmentStatus status,
            @RequestParam(defaultValue = "API_USER") String changedBy) {
        return shipmentMapper.toResponse(shipmentService.updateStatus(id, status, changedBy));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void cancel(@PathVariable UUID id,
                       @RequestParam(defaultValue = "Cancelled via API") String reason) {
        shipmentService.cancel(id, reason);
    }
}
