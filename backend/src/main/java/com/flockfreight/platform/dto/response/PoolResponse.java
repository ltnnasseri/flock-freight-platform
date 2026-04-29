package com.flockfreight.platform.dto.response;

import com.flockfreight.platform.domain.enums.PoolStatus;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Data
@Builder
public class PoolResponse {

    private UUID id;
    private String poolCode;
    private PoolStatus status;
    private String carrierName;
    private String carrierMcNumber;

    private List<ShipmentResponse> shipments;
    private int shipmentCount;

    private BigDecimal totalWeightLbs;
    private BigDecimal efficiencyScore;
    private BigDecimal routeDistanceMiles;

    private OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;
}
