package com.flockfreight.platform.integration;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.flockfreight.platform.domain.Shipper;
import com.flockfreight.platform.dto.request.CreateShipmentRequest;
import com.flockfreight.platform.repository.ShipperRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Integration tests: boot the full application context with H2 in-memory DB.
 * These tests verify the full request-response cycle including validation,
 * service logic, and persistence — no mocks.
 *
 * To run against real PostgreSQL, set spring.profiles.active=integrationdb
 * and provide DB_HOST, DB_PORT, DB_NAME, DB_USER, DB_PASS env vars.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
@DisplayName("Shipment Integration Tests")
class ShipmentIntegrationTest {

    @Autowired MockMvc mockMvc;
    @Autowired ObjectMapper objectMapper;
    @Autowired ShipperRepository shipperRepository;

    private Shipper testShipper;

    @BeforeEach
    void setUp() {
        testShipper = shipperRepository.save(Shipper.builder()
                .name("Integration Test Co")
                .email("integration@test.com")
                .companyCode("INTGR-" + System.currentTimeMillis())
                .build());
    }

    @Test
    @DisplayName("Full lifecycle: create → fetch → update status")
    void fullShipmentLifecycle() throws Exception {
        CreateShipmentRequest request = buildRequest("INTG-REF-001");

        // Create
        String createResponse = mockMvc.perform(post("/api/v1/shipments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("PENDING"))
                .andExpect(jsonPath("$.referenceNumber").value("INTG-REF-001"))
                .andReturn().getResponse().getContentAsString();

        String id = objectMapper.readTree(createResponse).get("id").asText();

        // Fetch by ID
        mockMvc.perform(get("/api/v1/shipments/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id));

        // Fetch by reference number
        mockMvc.perform(get("/api/v1/shipments/reference/INTG-REF-001"))
                .andExpect(status().isOk());

        // Update status: PENDING → POOLING
        mockMvc.perform(patch("/api/v1/shipments/{id}/status", id)
                        .param("status", "POOLING")
                        .param("changedBy", "INTEGRATION_TEST"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("POOLING"));
    }

    @Test
    @DisplayName("Duplicate reference number returns 422")
    void duplicateReferenceReturns422() throws Exception {
        CreateShipmentRequest request = buildRequest("DUPLICATE-REF");

        mockMvc.perform(post("/api/v1/shipments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/v1/shipments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnprocessableEntity());
    }

    @Test
    @DisplayName("Missing required fields returns 400")
    void missingFieldsReturns400() throws Exception {
        String incomplete = "{\"referenceNumber\": \"TEST\"}";

        mockMvc.perform(post("/api/v1/shipments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(incomplete))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors").exists());
    }

    @Test
    @DisplayName("Unknown shipment ID returns 404")
    void unknownIdReturns404() throws Exception {
        mockMvc.perform(get("/api/v1/shipments/00000000-0000-0000-0000-000000000000"))
                .andExpect(status().isNotFound());
    }

    private CreateShipmentRequest buildRequest(String refNumber) {
        OffsetDateTime now = OffsetDateTime.now();
        return CreateShipmentRequest.builder()
                .shipperId(testShipper.getId())
                .referenceNumber(refNumber)
                .originAddress("100 Wilshire Blvd")
                .originCity("Los Angeles")
                .originState("CA")
                .originZip("90001")
                .originLat(new BigDecimal("34.0522"))
                .originLon(new BigDecimal("-118.2437"))
                .destAddress("200 N Central Ave")
                .destCity("Phoenix")
                .destState("AZ")
                .destZip("85001")
                .destLat(new BigDecimal("33.4484"))
                .destLon(new BigDecimal("-112.0740"))
                .weightLbs(new BigDecimal("18000"))
                .linearFeet(new BigDecimal("24"))
                .palletCount(12)
                .commodityType("Consumer Goods")
                .pickupWindowStart(now.plusHours(2))
                .pickupWindowEnd(now.plusHours(6))
                .deliveryWindowStart(now.plusDays(1))
                .deliveryWindowEnd(now.plusDays(1).plusHours(6))
                .build();
    }
}
