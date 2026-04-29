package com.flockfreight.platform.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.flockfreight.platform.domain.Location;
import com.flockfreight.platform.domain.Shipment;
import com.flockfreight.platform.domain.Shipper;
import com.flockfreight.platform.domain.enums.ShipmentStatus;
import com.flockfreight.platform.dto.request.CreateShipmentRequest;
import com.flockfreight.platform.dto.response.ShipmentResponse;
import com.flockfreight.platform.exception.GlobalExceptionHandler;
import com.flockfreight.platform.exception.ResourceNotFoundException;
import com.flockfreight.platform.mapper.ShipmentMapper;
import com.flockfreight.platform.service.ShipmentService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ShipmentController.class)
@Import(GlobalExceptionHandler.class)
@DisplayName("ShipmentController")
class ShipmentControllerTest {

    @Autowired MockMvc mockMvc;
    @Autowired ObjectMapper objectMapper;

    @MockBean ShipmentService shipmentService;
    @MockBean ShipmentMapper shipmentMapper;

    @Test
    @DisplayName("POST /api/v1/shipments returns 201 with created shipment")
    void createShipmentReturns201() throws Exception {
        UUID shipperId = UUID.randomUUID();
        CreateShipmentRequest request = buildCreateRequest(shipperId);
        Shipment shipment = buildShipment(shipperId);
        ShipmentResponse response = buildShipmentResponse(shipment);

        given(shipmentService.create(any())).willReturn(shipment);
        given(shipmentMapper.toResponse(shipment)).willReturn(response);

        mockMvc.perform(post("/api/v1/shipments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.referenceNumber").value(response.getReferenceNumber()))
                .andExpect(jsonPath("$.status").value("PENDING"));
    }

    @Test
    @DisplayName("POST /api/v1/shipments returns 400 for invalid payload")
    void createShipmentReturns400ForInvalidPayload() throws Exception {
        String invalidJson = "{}";  // missing required fields

        mockMvc.perform(post("/api/v1/shipments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidJson))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("GET /api/v1/shipments/{id} returns 404 when not found")
    void getShipmentReturns404WhenNotFound() throws Exception {
        UUID unknownId = UUID.randomUUID();
        given(shipmentService.findById(unknownId))
                .willThrow(new ResourceNotFoundException("Shipment", unknownId));

        mockMvc.perform(get("/api/v1/shipments/{id}", unknownId))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("GET /api/v1/shipments/{id} returns 200 with shipment")
    void getShipmentReturns200() throws Exception {
        UUID shipperId = UUID.randomUUID();
        Shipment shipment = buildShipment(shipperId);
        ShipmentResponse response = buildShipmentResponse(shipment);

        given(shipmentService.findById(shipment.getId())).willReturn(shipment);
        given(shipmentMapper.toResponse(shipment)).willReturn(response);

        mockMvc.perform(get("/api/v1/shipments/{id}", shipment.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(response.getId().toString()));
    }

    // -------------------------------------------------------
    // Helpers
    // -------------------------------------------------------

    private CreateShipmentRequest buildCreateRequest(UUID shipperId) {
        OffsetDateTime now = OffsetDateTime.now();
        return CreateShipmentRequest.builder()
                .shipperId(shipperId)
                .referenceNumber("REF-TEST-001")
                .originAddress("123 Main St")
                .originCity("Los Angeles")
                .originState("CA")
                .originZip("90001")
                .destAddress("456 Oak Ave")
                .destCity("Phoenix")
                .destState("AZ")
                .destZip("85001")
                .weightLbs(new BigDecimal("15000"))
                .pickupWindowStart(now.plusHours(1))
                .pickupWindowEnd(now.plusHours(5))
                .deliveryWindowStart(now.plusDays(1))
                .deliveryWindowEnd(now.plusDays(1).plusHours(4))
                .build();
    }

    private Shipment buildShipment(UUID shipperId) {
        OffsetDateTime now = OffsetDateTime.now();
        Shipper shipper = Shipper.builder().id(shipperId).name("Test Co").build();
        return Shipment.builder()
                .id(UUID.randomUUID())
                .shipper(shipper)
                .referenceNumber("REF-TEST-001")
                .status(ShipmentStatus.PENDING)
                .origin(Location.builder().address("123 Main St").city("Los Angeles")
                        .state("CA").zip("90001").build())
                .destination(Location.builder().address("456 Oak Ave").city("Phoenix")
                        .state("AZ").zip("85001").build())
                .weightLbs(new BigDecimal("15000"))
                .pickupWindowStart(now.plusHours(1))
                .pickupWindowEnd(now.plusHours(5))
                .deliveryWindowStart(now.plusDays(1))
                .deliveryWindowEnd(now.plusDays(1).plusHours(4))
                .build();
    }

    private ShipmentResponse buildShipmentResponse(Shipment shipment) {
        return ShipmentResponse.builder()
                .id(shipment.getId())
                .shipperId(shipment.getShipper().getId())
                .shipperName(shipment.getShipper().getName())
                .referenceNumber(shipment.getReferenceNumber())
                .status(shipment.getStatus())
                .weightLbs(shipment.getWeightLbs())
                .origin(ShipmentResponse.LocationDto.builder()
                        .address("123 Main St").city("Los Angeles").state("CA").zip("90001").build())
                .destination(ShipmentResponse.LocationDto.builder()
                        .address("456 Oak Ave").city("Phoenix").state("AZ").zip("85001").build())
                .pickupWindowStart(shipment.getPickupWindowStart())
                .pickupWindowEnd(shipment.getPickupWindowEnd())
                .deliveryWindowStart(shipment.getDeliveryWindowStart())
                .deliveryWindowEnd(shipment.getDeliveryWindowEnd())
                .createdAt(OffsetDateTime.now())
                .updatedAt(OffsetDateTime.now())
                .build();
    }
}
