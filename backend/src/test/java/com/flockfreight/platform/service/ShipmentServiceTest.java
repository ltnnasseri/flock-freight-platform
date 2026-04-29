package com.flockfreight.platform.service;

import com.flockfreight.platform.domain.Location;
import com.flockfreight.platform.domain.Shipment;
import com.flockfreight.platform.domain.Shipper;
import com.flockfreight.platform.domain.enums.ShipmentStatus;
import com.flockfreight.platform.dto.request.CreateShipmentRequest;
import com.flockfreight.platform.exception.BusinessRuleException;
import com.flockfreight.platform.exception.ResourceNotFoundException;
import com.flockfreight.platform.repository.ShipmentRepository;
import com.flockfreight.platform.repository.ShipperRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("ShipmentService")
class ShipmentServiceTest {

    @Mock ShipmentRepository shipmentRepository;
    @Mock ShipperRepository shipperRepository;
    @Mock ApplicationEventPublisher eventPublisher;

    @InjectMocks ShipmentService shipmentService;

    @Nested
    @DisplayName("create()")
    class Create {

        @Test
        @DisplayName("creates and persists a shipment successfully")
        void createsShipmentSuccessfully() {
            Shipper shipper = buildShipper();
            CreateShipmentRequest request = buildCreateRequest(shipper.getId());

            given(shipmentRepository.existsByReferenceNumber(any())).willReturn(false);
            given(shipperRepository.findById(shipper.getId())).willReturn(Optional.of(shipper));
            given(shipmentRepository.save(any())).willAnswer(inv -> inv.getArgument(0));

            Shipment result = shipmentService.create(request);

            assertThat(result.getReferenceNumber()).isEqualTo(request.getReferenceNumber());
            assertThat(result.getStatus()).isEqualTo(ShipmentStatus.PENDING);
            assertThat(result.getWeightLbs()).isEqualTo(request.getWeightLbs());

            then(shipmentRepository).should().save(any(Shipment.class));
        }

        @Test
        @DisplayName("throws BusinessRuleException for duplicate reference number")
        void throwsOnDuplicateReference() {
            CreateShipmentRequest request = buildCreateRequest(UUID.randomUUID());
            given(shipmentRepository.existsByReferenceNumber(request.getReferenceNumber()))
                    .willReturn(true);

            assertThatThrownBy(() -> shipmentService.create(request))
                    .isInstanceOf(BusinessRuleException.class)
                    .hasMessageContaining("already exists");

            then(shipmentRepository).should(never()).save(any());
        }

        @Test
        @DisplayName("throws ResourceNotFoundException when shipper does not exist")
        void throwsWhenShipperNotFound() {
            UUID unknownShipperId = UUID.randomUUID();
            CreateShipmentRequest request = buildCreateRequest(unknownShipperId);

            given(shipmentRepository.existsByReferenceNumber(any())).willReturn(false);
            given(shipperRepository.findById(unknownShipperId)).willReturn(Optional.empty());

            assertThatThrownBy(() -> shipmentService.create(request))
                    .isInstanceOf(ResourceNotFoundException.class)
                    .hasMessageContaining("Shipper");
        }
    }

    @Nested
    @DisplayName("updateStatus()")
    class UpdateStatus {

        @Test
        @DisplayName("transitions status and publishes an event")
        void transitionsStatusAndPublishesEvent() {
            Shipment shipment = buildShipment(ShipmentStatus.PENDING);
            given(shipmentRepository.findById(shipment.getId()))
                    .willReturn(Optional.of(shipment));
            given(shipmentRepository.save(any())).willAnswer(inv -> inv.getArgument(0));

            Shipment result = shipmentService.updateStatus(
                    shipment.getId(), ShipmentStatus.POOLING, "TESTER");

            assertThat(result.getStatus()).isEqualTo(ShipmentStatus.POOLING);
            then(eventPublisher).should().publishEvent(any());
        }

        @Test
        @DisplayName("throws IllegalStateException for invalid status transition")
        void throwsOnInvalidTransition() {
            Shipment shipment = buildShipment(ShipmentStatus.DELIVERED);
            given(shipmentRepository.findById(shipment.getId()))
                    .willReturn(Optional.of(shipment));

            assertThatThrownBy(() ->
                    shipmentService.updateStatus(shipment.getId(), ShipmentStatus.PENDING, "TESTER"))
                    .isInstanceOf(IllegalStateException.class);
        }
    }

    // -------------------------------------------------------
    // Helpers
    // -------------------------------------------------------

    private Shipper buildShipper() {
        return Shipper.builder()
                .id(UUID.randomUUID())
                .name("Test Shipper")
                .email("test@shipper.com")
                .companyCode("TSTCO")
                .build();
    }

    private Shipment buildShipment(ShipmentStatus status) {
        OffsetDateTime now = OffsetDateTime.now();
        return Shipment.builder()
                .id(UUID.randomUUID())
                .shipper(buildShipper())
                .referenceNumber("REF-001")
                .status(status)
                .origin(Location.builder().address("A").city("LA").state("CA")
                        .zip("90001").build())
                .destination(Location.builder().address("B").city("Phoenix").state("AZ")
                        .zip("85001").build())
                .weightLbs(new BigDecimal("10000"))
                .pickupWindowStart(now)
                .pickupWindowEnd(now.plusHours(4))
                .deliveryWindowStart(now.plusDays(1))
                .deliveryWindowEnd(now.plusDays(1).plusHours(4))
                .build();
    }

    private CreateShipmentRequest buildCreateRequest(UUID shipperId) {
        OffsetDateTime now = OffsetDateTime.now();
        return CreateShipmentRequest.builder()
                .shipperId(shipperId)
                .referenceNumber("REF-" + UUID.randomUUID())
                .originAddress("123 Main St")
                .originCity("Los Angeles")
                .originState("CA")
                .originZip("90001")
                .destAddress("456 Oak Ave")
                .destCity("Phoenix")
                .destState("AZ")
                .destZip("85001")
                .weightLbs(new BigDecimal("15000"))
                .pickupWindowStart(now)
                .pickupWindowEnd(now.plusHours(4))
                .deliveryWindowStart(now.plusDays(1))
                .deliveryWindowEnd(now.plusDays(1).plusHours(4))
                .build();
    }
}
