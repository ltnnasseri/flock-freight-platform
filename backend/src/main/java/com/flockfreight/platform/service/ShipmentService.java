package com.flockfreight.platform.service;

import com.flockfreight.platform.domain.Location;
import com.flockfreight.platform.domain.Shipment;
import com.flockfreight.platform.domain.Shipper;
import com.flockfreight.platform.domain.enums.ShipmentStatus;
import com.flockfreight.platform.dto.request.CreateShipmentRequest;
import com.flockfreight.platform.event.ShipmentStatusChangedEvent;
import com.flockfreight.platform.exception.BusinessRuleException;
import com.flockfreight.platform.exception.ResourceNotFoundException;
import com.flockfreight.platform.repository.ShipmentRepository;
import com.flockfreight.platform.repository.ShipperRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class ShipmentService {

    private final ShipmentRepository shipmentRepository;
    private final ShipperRepository shipperRepository;
    private final ApplicationEventPublisher eventPublisher;

    @Transactional
    public Shipment create(CreateShipmentRequest request) {
        if (shipmentRepository.existsByReferenceNumber(request.getReferenceNumber())) {
            throw new BusinessRuleException("DUPLICATE_REFERENCE",
                    "Shipment with reference number already exists: " + request.getReferenceNumber());
        }

        Shipper shipper = shipperRepository.findById(request.getShipperId())
                .orElseThrow(() -> new ResourceNotFoundException("Shipper", request.getShipperId()));

        Location origin = Location.builder()
                .address(request.getOriginAddress())
                .city(request.getOriginCity())
                .state(request.getOriginState())
                .zip(request.getOriginZip())
                .lat(request.getOriginLat())
                .lon(request.getOriginLon())
                .build();

        Location destination = Location.builder()
                .address(request.getDestAddress())
                .city(request.getDestCity())
                .state(request.getDestState())
                .zip(request.getDestZip())
                .lat(request.getDestLat())
                .lon(request.getDestLon())
                .build();

        Shipment shipment = Shipment.builder()
                .shipper(shipper)
                .referenceNumber(request.getReferenceNumber())
                .origin(origin)
                .destination(destination)
                .weightLbs(request.getWeightLbs())
                .linearFeet(request.getLinearFeet())
                .palletCount(request.getPalletCount())
                .commodityType(request.getCommodityType())
                .hazmat(request.isHazmat())
                .temperatureControlled(request.isTemperatureControlled())
                .pickupWindowStart(request.getPickupWindowStart())
                .pickupWindowEnd(request.getPickupWindowEnd())
                .deliveryWindowStart(request.getDeliveryWindowStart())
                .deliveryWindowEnd(request.getDeliveryWindowEnd())
                .build();

        Shipment saved = shipmentRepository.save(shipment);
        log.info("Created shipment id={} ref={}", saved.getId(), saved.getReferenceNumber());
        return saved;
    }

    public Shipment findById(UUID id) {
        return shipmentRepository.findByIdWithShipper(id)
                .orElseThrow(() -> new ResourceNotFoundException("Shipment", id));
    }

    public Shipment findByReferenceNumber(String referenceNumber) {
        return shipmentRepository.findByReferenceNumber(referenceNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Shipment", "referenceNumber", referenceNumber));
    }

    public Page<Shipment> findAll(Pageable pageable) {
        return shipmentRepository.findAll(pageable);
    }

    public Page<Shipment> findByStatus(ShipmentStatus status, Pageable pageable) {
        return shipmentRepository.findByStatus(status, pageable);
    }

    public Page<Shipment> findByShipper(UUID shipperId, Pageable pageable) {
        return shipmentRepository.findByShipperId(shipperId, pageable);
    }

    @Transactional
    public Shipment updateStatus(UUID id, ShipmentStatus newStatus, String changedBy) {
        Shipment shipment = shipmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Shipment", id));

        ShipmentStatus previousStatus = shipment.getStatus();
        shipment.transitionTo(newStatus);

        Shipment saved = shipmentRepository.save(shipment);

        eventPublisher.publishEvent(
                new ShipmentStatusChangedEvent(this, id, previousStatus, newStatus, changedBy));

        return saved;
    }

    @Transactional
    public void cancel(UUID id, String reason) {
        updateStatus(id, ShipmentStatus.CANCELLED, reason);
    }
}
