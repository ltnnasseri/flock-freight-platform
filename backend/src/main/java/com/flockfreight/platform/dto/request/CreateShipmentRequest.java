package com.flockfreight.platform.dto.request;

import jakarta.validation.constraints.*;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

@Data
@Builder
public class CreateShipmentRequest {

    @NotNull
    private UUID shipperId;

    @NotBlank
    @Size(max = 100)
    private String referenceNumber;

    // Origin
    @NotBlank private String originAddress;
    @NotBlank private String originCity;
    @NotBlank @Size(min = 2, max = 2) private String originState;
    @NotBlank @Size(min = 5, max = 10) private String originZip;
    private BigDecimal originLat;
    private BigDecimal originLon;

    // Destination
    @NotBlank private String destAddress;
    @NotBlank private String destCity;
    @NotBlank @Size(min = 2, max = 2) private String destState;
    @NotBlank @Size(min = 5, max = 10) private String destZip;
    private BigDecimal destLat;
    private BigDecimal destLon;

    @NotNull
    @Positive
    @DecimalMax("44000")
    private BigDecimal weightLbs;

    @Positive
    private BigDecimal linearFeet;

    @Positive
    private Integer palletCount;

    private String commodityType;

    @Builder.Default
    private boolean hazmat = false;

    @Builder.Default
    private boolean temperatureControlled = false;

    @NotNull
    private OffsetDateTime pickupWindowStart;

    @NotNull
    private OffsetDateTime pickupWindowEnd;

    @NotNull
    private OffsetDateTime deliveryWindowStart;

    @NotNull
    private OffsetDateTime deliveryWindowEnd;
}
