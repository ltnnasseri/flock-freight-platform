package com.flockfreight.platform.dto.response;

import com.flockfreight.platform.domain.enums.ShipmentStatus;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

@Data
@Builder
public class ShipmentResponse {

    private UUID id;
    private UUID shipperId;
    private String shipperName;
    private String referenceNumber;
    private ShipmentStatus status;

    private LocationDto origin;
    private LocationDto destination;

    private BigDecimal weightLbs;
    private BigDecimal linearFeet;
    private Integer palletCount;
    private String commodityType;
    private boolean hazmat;
    private boolean temperatureControlled;

    private OffsetDateTime pickupWindowStart;
    private OffsetDateTime pickupWindowEnd;
    private OffsetDateTime deliveryWindowStart;
    private OffsetDateTime deliveryWindowEnd;

    private Long quotedRateCents;
    private Long finalRateCents;

    private String poolCode;

    private OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;

    @Data
    @Builder
    public static class LocationDto {
        private String address;
        private String city;
        private String state;
        private String zip;
        private BigDecimal lat;
        private BigDecimal lon;
    }
}
