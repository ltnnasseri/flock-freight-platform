package com.flockfreight.platform.controller;

import com.flockfreight.platform.domain.ShipmentPool;
import com.flockfreight.platform.domain.enums.PoolStatus;
import com.flockfreight.platform.domain.enums.PoolingStrategy;
import com.flockfreight.platform.dto.response.PagedResponse;
import com.flockfreight.platform.dto.response.PoolResponse;
import com.flockfreight.platform.mapper.ShipmentMapper;
import com.flockfreight.platform.service.PoolingService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/pools")
@RequiredArgsConstructor
public class PoolController {

    private final PoolingService poolingService;
    private final ShipmentMapper shipmentMapper;

    @GetMapping("/{id}")
    public PoolResponse getById(@PathVariable UUID id) {
        return shipmentMapper.toPoolResponse(poolingService.findById(id));
    }

    @GetMapping
    public PagedResponse<PoolResponse> list(
            @RequestParam(required = false) PoolStatus status,
            @PageableDefault(size = 20, sort = "createdAt") Pageable pageable) {

        Page<ShipmentPool> page = poolingService.findAll(pageable);
        return PagedResponse.<PoolResponse>builder()
                .content(page.getContent().stream().map(shipmentMapper::toPoolResponse).toList())
                .page(page.getNumber())
                .size(page.getSize())
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .last(page.isLast())
                .build();
    }

    /**
     * Triggers a pooling cycle on demand (useful for testing and manual operations).
     */
    @PostMapping("/cycle")
    public ResponseEntity<Map<String, Object>> triggerPoolingCycle(
            @RequestParam(defaultValue = "GEOGRAPHIC") PoolingStrategy strategy) {

        PoolingService.PoolingCycleResult result = poolingService.runPoolingCycle(strategy);
        return ResponseEntity.ok(Map.of(
                "poolsCreated", result.poolsCreated(),
                "shipmentsPooled", result.shipmentsPooled(),
                "shipmentsUnmatched", result.shipmentsUnmatched(),
                "averageEfficiency", result.averageEfficiency()
        ));
    }

    @PostMapping("/{id}/confirm")
    public PoolResponse confirmPool(@PathVariable UUID id) {
        return shipmentMapper.toPoolResponse(poolingService.confirmPool(id));
    }

    @PostMapping("/{id}/dissolve")
    public PoolResponse dissolvePool(@PathVariable UUID id) {
        return shipmentMapper.toPoolResponse(poolingService.dissolvePool(id));
    }
}
