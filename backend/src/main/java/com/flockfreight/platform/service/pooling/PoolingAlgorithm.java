package com.flockfreight.platform.service.pooling;

import com.flockfreight.platform.domain.Shipment;
import com.flockfreight.platform.domain.ShipmentPool;
import com.flockfreight.platform.domain.enums.PoolingStrategy;

import java.util.List;

/**
 * Strategy interface for the pooling algorithm.
 * Each implementation represents a different optimization objective.
 *
 * Design Pattern: Strategy
 * - Allows the pooling algorithm to be swapped at runtime without
 *   changing the PoolingService that orchestrates the process.
 */
public interface PoolingAlgorithm {

    PoolingStrategy getStrategy();

    /**
     * Groups a list of candidate shipments into pools.
     * Implementations must ensure no pool exceeds 3 shipments.
     *
     * @param candidates  pending shipments to be pooled
     * @param maxCapacityLbs maximum truck weight capacity
     * @return a list of pools (each with 2-3 shipments), unmatched candidates are excluded
     */
    List<ShipmentPool> pool(List<Shipment> candidates, double maxCapacityLbs);

    /**
     * Calculates a 0.0–1.0 efficiency score for a proposed pool.
     * Higher = better lane overlap and weight utilization.
     */
    double calculateEfficiency(ShipmentPool pool, double maxCapacityLbs);
}
