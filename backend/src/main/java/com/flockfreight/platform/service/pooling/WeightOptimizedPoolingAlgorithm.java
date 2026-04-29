package com.flockfreight.platform.service.pooling;

import com.flockfreight.platform.domain.Shipment;
import com.flockfreight.platform.domain.ShipmentPool;
import com.flockfreight.platform.domain.enums.PoolingStrategy;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;

/**
 * Maximises truck weight utilization using a bin-packing heuristic.
 * Sorts shipments by weight descending and greedily fills trucks to capacity.
 */
@Component
public class WeightOptimizedPoolingAlgorithm implements PoolingAlgorithm {

    private static final int MAX_SHIPMENTS_PER_POOL = 3;

    @Override
    public PoolingStrategy getStrategy() {
        return PoolingStrategy.WEIGHT_OPTIMIZED;
    }

    @Override
    public List<ShipmentPool> pool(List<Shipment> candidates, double maxCapacityLbs) {
        List<ShipmentPool> pools = new ArrayList<>();

        // Sort descending by weight — heavier shipments anchor pools first
        List<Shipment> sorted = new ArrayList<>(candidates);
        sorted.sort(Comparator.comparingDouble(s -> -s.getWeightLbs().doubleValue()));

        List<Shipment> remaining = new ArrayList<>(sorted);

        while (!remaining.isEmpty()) {
            Shipment anchor = remaining.remove(0);
            List<Shipment> poolShipments = new ArrayList<>();
            poolShipments.add(anchor);

            double capacity = maxCapacityLbs - anchor.getWeightLbs().doubleValue();

            Iterator<Shipment> it = remaining.iterator();
            while (it.hasNext() && poolShipments.size() < MAX_SHIPMENTS_PER_POOL) {
                Shipment candidate = it.next();
                if (candidate.getWeightLbs().doubleValue() <= capacity
                        && timeWindowsOverlap(anchor, candidate)) {
                    poolShipments.add(candidate);
                    capacity -= candidate.getWeightLbs().doubleValue();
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
        }

        return pools;
    }

    @Override
    public double calculateEfficiency(ShipmentPool pool, double maxCapacityLbs) {
        if (pool.getTotalWeightLbs() == null) return 0.0;
        return pool.getTotalWeightLbs().doubleValue() / maxCapacityLbs;
    }

    private boolean timeWindowsOverlap(Shipment a, Shipment b) {
        return !a.getPickupWindowEnd().isBefore(b.getPickupWindowStart())
                && !b.getPickupWindowEnd().isBefore(a.getPickupWindowStart());
    }

    private ShipmentPool buildPool(List<Shipment> shipments) {
        ShipmentPool pool = ShipmentPool.builder()
                .poolCode("POOL-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase())
                .build();
        pool.getShipments().addAll(shipments);
        pool.recalculateTotalWeight();
        return pool;
    }
}
