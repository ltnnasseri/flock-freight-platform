package com.flockfreight.platform.service;

import com.flockfreight.platform.domain.Location;
import com.flockfreight.platform.domain.Shipment;
import com.flockfreight.platform.domain.ShipmentPool;
import com.flockfreight.platform.domain.Shipper;
import com.flockfreight.platform.domain.enums.PoolingStrategy;
import com.flockfreight.platform.service.pooling.GeographicPoolingAlgorithm;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;

@DisplayName("GeographicPoolingAlgorithm")
class GeographicPoolingAlgorithmTest {

    private GeographicPoolingAlgorithm algorithm;
    private static final double MAX_CAPACITY = 44000.0;

    @BeforeEach
    void setUp() {
        algorithm = new GeographicPoolingAlgorithm();
        ReflectionTestUtils.setField(algorithm, "maxDistanceDeviationMiles", 150.0);
    }

    @Nested
    @DisplayName("getStrategy()")
    class GetStrategy {
        @Test
        void returnsGeographic() {
            assertThat(algorithm.getStrategy()).isEqualTo(PoolingStrategy.GEOGRAPHIC);
        }
    }

    @Nested
    @DisplayName("pool()")
    class Pool {

        @Test
        @DisplayName("forms a pool when two shipments share a lane and have overlapping pickup windows")
        void formsPoolForCompatibleShipments() {
            Shipment s1 = buildShipment("900", "850", 15000, 0);
            Shipment s2 = buildShipment("900", "850", 12000, 0); // same lane key "900-850"

            List<ShipmentPool> pools = algorithm.pool(List.of(s1, s2), MAX_CAPACITY);

            assertThat(pools).hasSize(1);
            assertThat(pools.get(0).getShipments()).hasSize(2);
        }

        @Test
        @DisplayName("does not pool more than 3 shipments together")
        void capsPoolAtThreeShipments() {
            // All 4 on the same lane — algorithm must cap each pool at 3 shipments
            List<Shipment> candidates = List.of(
                    buildShipment("900", "850", 8000, 0),
                    buildShipment("900", "850", 8000, 0),
                    buildShipment("900", "850", 8000, 0),
                    buildShipment("900", "850", 8000, 0)
            );

            List<ShipmentPool> pools = algorithm.pool(candidates, MAX_CAPACITY);

            pools.forEach(p -> assertThat(p.getShipments().size()).isLessThanOrEqualTo(3));
        }

        @Test
        @DisplayName("does not pool shipments with non-overlapping pickup windows")
        void excludesNonOverlappingWindows() {
            OffsetDateTime now = OffsetDateTime.now();
            Shipment s1 = buildShipmentWithWindow("900", "850", 10000,
                    now, now.plusHours(2));
            Shipment s2 = buildShipmentWithWindow("900", "850", 10000,
                    now.plusHours(5), now.plusHours(8));

            List<ShipmentPool> pools = algorithm.pool(List.of(s1, s2), MAX_CAPACITY);

            assertThat(pools).isEmpty();
        }

        @Test
        @DisplayName("returns empty list when candidates list is empty")
        void returnsEmptyForNoCandidates() {
            List<ShipmentPool> pools = algorithm.pool(List.of(), MAX_CAPACITY);
            assertThat(pools).isEmpty();
        }

        @Test
        @DisplayName("does not form a pool with a single unmatched shipment")
        void doesNotPoolSingleShipment() {
            Shipment single = buildShipment("999", "111", 5000, 0);

            List<ShipmentPool> pools = algorithm.pool(List.of(single), MAX_CAPACITY);

            assertThat(pools).isEmpty();
        }

        @Test
        @DisplayName("respects weight capacity — does not exceed maxCapacityLbs")
        void respectsWeightCapacity() {
            Shipment s1 = buildShipment("900", "850", 30000, 0);
            Shipment s2 = buildShipment("900", "850", 20000, 0); // together = 50000 > 44000

            List<ShipmentPool> pools = algorithm.pool(List.of(s1, s2), MAX_CAPACITY);

            assertThat(pools).isEmpty();
        }
    }

    @Nested
    @DisplayName("calculateEfficiency()")
    class CalculateEfficiency {

        @Test
        @DisplayName("returns a value between 0 and 1")
        void efficiencyInRange() {
            Shipment s1 = buildShipment("900", "850", 20000, 0);
            Shipment s2 = buildShipment("900", "850", 15000, 0); // same lane key "900-850"
            List<ShipmentPool> pools = algorithm.pool(List.of(s1, s2), MAX_CAPACITY);

            assertThat(pools).isNotEmpty();
            double efficiency = algorithm.calculateEfficiency(pools.get(0), MAX_CAPACITY);
            assertThat(efficiency).isBetween(0.0, 1.0);
        }
    }

    // -------------------------------------------------------
    // Helpers
    // -------------------------------------------------------

    private Shipment buildShipment(String originZipPrefix, String destZipPrefix,
                                    double weightLbs, int pickupOffsetHours) {
        OffsetDateTime now = OffsetDateTime.now();
        return buildShipmentWithWindow(originZipPrefix, destZipPrefix, weightLbs,
                now.plusHours(pickupOffsetHours), now.plusHours(pickupOffsetHours + 4));
    }

    private Shipment buildShipmentWithWindow(String originZipPrefix, String destZipPrefix,
                                              double weightLbs,
                                              OffsetDateTime pickupStart,
                                              OffsetDateTime pickupEnd) {
        Shipper shipper = Shipper.builder().id(UUID.randomUUID()).name("Test Co").build();

        Location origin = Location.builder()
                .address("123 Main St").city("Los Angeles").state("CA")
                .zip(originZipPrefix + "01")
                .lat(new BigDecimal("34.0522")).lon(new BigDecimal("-118.2437"))
                .build();

        Location dest = Location.builder()
                .address("456 Oak Ave").city("Phoenix").state("AZ")
                .zip(destZipPrefix + "01")
                .lat(new BigDecimal("33.4484")).lon(new BigDecimal("-112.0740"))
                .build();

        return Shipment.builder()
                .id(UUID.randomUUID())
                .shipper(shipper)
                .referenceNumber("REF-" + UUID.randomUUID())
                .origin(origin)
                .destination(dest)
                .weightLbs(new BigDecimal(weightLbs))
                .pickupWindowStart(pickupStart)
                .pickupWindowEnd(pickupEnd)
                .deliveryWindowStart(pickupStart.plusDays(1))
                .deliveryWindowEnd(pickupEnd.plusDays(1))
                .build();
    }
}
