package com.flockfreight.platform.service.pooling;

import com.flockfreight.platform.domain.Shipment;
import com.flockfreight.platform.domain.ShipmentPool;
import com.flockfreight.platform.domain.enums.PoolingStrategy;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.util.*;

/**
 * Groups shipments by geographic lane similarity.
 * Two shipments are lane-compatible if their origins and destinations
 * are within the configured distance deviation threshold.
 *
 * Algorithm:
 * 1. Group candidates by 3-digit ZIP prefix pair (lane key)
 * 2. Within each lane group, greedily form pools of up to 3 shipments
 *    that fit within weight capacity
 * 3. Score each pool by combined weight utilization + time window overlap
 */
@Component
public class GeographicPoolingAlgorithm implements PoolingAlgorithm {

    private static final int MAX_SHIPMENTS_PER_POOL = 3;

    @Value("${app.pooling.max-distance-deviation-miles:150}")
    private double maxDistanceDeviationMiles;

    @Override
    public PoolingStrategy getStrategy() {
        return PoolingStrategy.GEOGRAPHIC;
    }

    @Override
    public List<ShipmentPool> pool(List<Shipment> candidates, double maxCapacityLbs) {
        List<ShipmentPool> pools = new ArrayList<>();

        // Group by lane key for O(n) initial bucketing
        Map<String, List<Shipment>> laneGroups = new LinkedHashMap<>();
        for (Shipment s : candidates) {
            laneGroups.computeIfAbsent(s.getLaneKey(), k -> new ArrayList<>()).add(s);
        }

        for (List<Shipment> laneShipments : laneGroups.values()) {
            pools.addAll(formPoolsFromLane(laneShipments, maxCapacityLbs));
        }

        return pools;
    }

    private List<ShipmentPool> formPoolsFromLane(List<Shipment> shipments, double maxCapacityLbs) {
        List<ShipmentPool> pools = new ArrayList<>();
        List<Shipment> remaining = new ArrayList<>(shipments);

        while (!remaining.isEmpty()) {
            Shipment anchor = remaining.remove(0);
            List<Shipment> poolShipments = new ArrayList<>();
            poolShipments.add(anchor);

            double currentWeight = anchor.getWeightLbs().doubleValue();

            Iterator<Shipment> it = remaining.iterator();
            while (it.hasNext() && poolShipments.size() < MAX_SHIPMENTS_PER_POOL) {
                Shipment candidate = it.next();
                double candidateWeight = candidate.getWeightLbs().doubleValue();

                if (currentWeight + candidateWeight <= maxCapacityLbs
                        && timeWindowsOverlap(anchor, candidate)
                        && geographicDeviation(anchor, candidate) <= maxDistanceDeviationMiles) {
                    poolShipments.add(candidate);
                    currentWeight += candidateWeight;
                    it.remove();
                }
            }

            if (poolShipments.size() >= 2) {
                ShipmentPool pool = buildPool(poolShipments);
                pool.setEfficiencyScore(
                        BigDecimal.valueOf(calculateEfficiency(pool, maxCapacityLbs))
                                .setScale(4, RoundingMode.HALF_UP)
                );
                pools.add(pool);
            }
            // Single-shipment leftovers remain unmatched this cycle
        }

        return pools;
    }

    /**
     * Checks if two shipments have overlapping pickup windows.
     * Required so they can be consolidated onto a single truck.
     */
    private boolean timeWindowsOverlap(Shipment a, Shipment b) {
        return !a.getPickupWindowEnd().isBefore(b.getPickupWindowStart())
                && !b.getPickupWindowEnd().isBefore(a.getPickupWindowStart());
    }

    /**
     * Estimates detour distance by comparing origin-to-origin and dest-to-dest separation.
     * When lat/lon coordinates are absent, returns 0 — the lane key (3-digit ZIP prefix)
     * already groups shipments by corridor, so missing coordinates are treated as
     * geographically compatible within the same lane.
     * A production implementation would use a routing API (e.g. HERE, Google Maps).
     */
    private double geographicDeviation(Shipment anchor, Shipment candidate) {
        double originDev = anchor.getOrigin().distanceMilesTo(candidate.getOrigin());
        double destDev = anchor.getDestination().distanceMilesTo(candidate.getDestination());
        if (originDev == Double.MAX_VALUE || destDev == Double.MAX_VALUE) {
            return 0.0;
        }
        return Math.max(originDev, destDev);
    }

    @Override
    public double calculateEfficiency(ShipmentPool pool, double maxCapacityLbs) {
        double weightUtilization = pool.getTotalWeightLbs() != null
                ? pool.getTotalWeightLbs().doubleValue() / maxCapacityLbs
                : 0.0;
        double shipmentBonus = (pool.getShipments().size() - 1) * 0.1;  // bonus for multi-shipment
        return Math.min(1.0, weightUtilization + shipmentBonus);
    }

    private ShipmentPool buildPool(List<Shipment> shipments) {
        ShipmentPool pool = ShipmentPool.builder()
                .poolCode(generatePoolCode())
                .build();
        pool.getShipments().addAll(shipments);
        pool.recalculateTotalWeight();
        return pool;
    }

    private String generatePoolCode() {
        return "POOL-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }
}
