package com.flockfreight.platform.service;

import com.flockfreight.platform.domain.Shipment;
import com.flockfreight.platform.domain.ShipmentPool;
import com.flockfreight.platform.domain.enums.PoolStatus;
import com.flockfreight.platform.domain.enums.PoolingStrategy;
import com.flockfreight.platform.domain.enums.ShipmentStatus;
import com.flockfreight.platform.exception.ResourceNotFoundException;
import com.flockfreight.platform.repository.ShipmentPoolRepository;
import com.flockfreight.platform.repository.ShipmentRepository;
import com.flockfreight.platform.service.pooling.PoolingAlgorithm;
import com.flockfreight.platform.service.pooling.PoolingAlgorithmFactory;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Orchestrates the shipment pooling lifecycle.
 * Runs on a scheduled cycle to collect PENDING shipments and form pools.
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class PoolingService {

    private final ShipmentRepository shipmentRepository;
    private final ShipmentPoolRepository poolRepository;
    private final PoolingAlgorithmFactory algorithmFactory;
    private final ShipmentService shipmentService;

    @Value("${app.pooling.max-weight-per-pool-lbs:44000}")
    private double maxWeightPerPoolLbs;

    @Value("${app.pooling.pool-window-minutes:30}")
    private int poolWindowMinutes;

    /**
     * Scheduled pooling cycle: runs every 15 minutes in production.
     * Only picks up shipments with pickup windows due in the next N minutes
     * to avoid pooling freight that is not ready to move yet.
     */
    @Scheduled(fixedRateString = "${app.pooling.cycle-rate-ms:900000}")
    @Transactional
    public void runScheduledPoolingCycle() {
        log.info("Starting scheduled pooling cycle");
        PoolingCycleResult result = runScheduledPoolingCycle(PoolingStrategy.GEOGRAPHIC);
        log.info("Pooling cycle complete: poolsCreated={}, shipmentsPooled={}, unmatched={}",
                result.poolsCreated(), result.shipmentsPooled(), result.shipmentsUnmatched());
    }

    @Transactional
    public PoolingCycleResult runScheduledPoolingCycle(PoolingStrategy strategy) {
        OffsetDateTime now = OffsetDateTime.now();
        OffsetDateTime windowEnd = now.plusMinutes(poolWindowMinutes);
        List<Shipment> candidates = shipmentRepository.findPoolingCandidates(now, windowEnd);
        return executePoolingCycle(strategy, candidates);
    }

    /**
     * Manual pooling cycle triggered via the REST API.
     * Pools ALL pending shipments regardless of pickup window timing —
     * useful for operators who want to form pools on demand.
     */
    @Transactional
    public PoolingCycleResult runPoolingCycle(PoolingStrategy strategy) {
        List<Shipment> candidates = shipmentRepository.findAllPendingCandidates();
        log.info("Manual pooling cycle: found {} PENDING candidates", candidates.size());
        if (candidates.isEmpty()) {
            return new PoolingCycleResult(0, 0, 0, 0.0);
        }

        return executePoolingCycle(strategy, candidates);
    }

    private PoolingCycleResult executePoolingCycle(PoolingStrategy strategy, List<Shipment> candidates) {
        if (candidates.isEmpty()) {
            return new PoolingCycleResult(0, 0, 0, 0.0);
        }

        PoolingAlgorithm algorithm = algorithmFactory.getAlgorithm(strategy);
        List<ShipmentPool> pools = algorithm.pool(candidates, maxWeightPerPoolLbs);

        int shipmentsPooled = 0;
        for (ShipmentPool pool : pools) {
            pool.setStatus(PoolStatus.FORMING);
            ShipmentPool saved = poolRepository.save(pool);

            // PENDING → POOLING: shipment is assigned to a forming pool
            // It becomes POOLED when the pool is confirmed by an operator
            for (Shipment shipment : saved.getShipments()) {
                shipmentService.updateStatus(shipment.getId(), ShipmentStatus.POOLING, "SYSTEM");
                shipmentsPooled++;
            }
        }

        double avgEfficiency = pools.stream()
                .filter(p -> p.getEfficiencyScore() != null)
                .mapToDouble(p -> p.getEfficiencyScore().doubleValue())
                .average()
                .orElse(0.0);

        return new PoolingCycleResult(
                pools.size(),
                shipmentsPooled,
                candidates.size() - shipmentsPooled,
                avgEfficiency
        );
    }

    public ShipmentPool findById(UUID id) {
        return poolRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("ShipmentPool", id));
    }

    public Page<ShipmentPool> findAll(Pageable pageable) {
        return poolRepository.findAll(pageable);
    }

    public List<ShipmentPool> findByStatus(PoolStatus status) {
        return poolRepository.findByStatus(status);
    }

    @Transactional
    public ShipmentPool confirmPool(UUID poolId) {
        ShipmentPool pool = findById(poolId);
        if (pool.getStatus() != PoolStatus.FORMING) {
            throw new IllegalStateException("Pool " + poolId + " is not in FORMING status");
        }
        pool.setStatus(PoolStatus.CONFIRMED);
        // POOLING → POOLED: pool is now confirmed, shipments are officially pooled
        for (Shipment shipment : pool.getShipments()) {
            shipmentService.updateStatus(shipment.getId(), ShipmentStatus.POOLED, "SYSTEM");
        }
        return poolRepository.save(pool);
    }

    @Transactional
    public ShipmentPool dissolvePool(UUID poolId) {
        ShipmentPool pool = findById(poolId);
        pool.setStatus(PoolStatus.DISSOLVED);
        for (Shipment shipment : pool.getShipments()) {
            shipmentService.updateStatus(shipment.getId(), ShipmentStatus.PENDING, "SYSTEM_DISSOLVED");
        }
        return poolRepository.save(pool);
    }

    public record PoolingCycleResult(int poolsCreated, int shipmentsPooled,
                                      int shipmentsUnmatched, double averageEfficiency) {}
}
