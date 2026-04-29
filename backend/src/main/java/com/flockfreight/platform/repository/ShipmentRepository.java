package com.flockfreight.platform.repository;

import com.flockfreight.platform.domain.Shipment;
import com.flockfreight.platform.domain.enums.ShipmentStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ShipmentRepository extends JpaRepository<Shipment, UUID> {

    Optional<Shipment> findByReferenceNumber(String referenceNumber);

    Page<Shipment> findByShipperId(UUID shipperId, Pageable pageable);

    Page<Shipment> findByStatus(ShipmentStatus status, Pageable pageable);

    /**
     * Finds PENDING shipments whose pickup window overlaps with the given range.
     * Used by the scheduled pooling cycle (narrow window = shipments due soon).
     */
    @Query("""
            SELECT s FROM Shipment s
            WHERE s.status = 'PENDING'
              AND s.pickupWindowStart <= :windowEnd
              AND s.pickupWindowEnd >= :windowStart
            ORDER BY s.pickupWindowStart ASC
            """)
    List<Shipment> findPoolingCandidates(
            @Param("windowStart") OffsetDateTime windowStart,
            @Param("windowEnd") OffsetDateTime windowEnd);

    /**
     * Finds ALL PENDING shipments regardless of pickup window.
     * Used by the manually-triggered pooling cycle so operators can pool
     * any pending shipments on demand, not just those due in the next N minutes.
     */
    @Query("SELECT s FROM Shipment s WHERE s.status = 'PENDING' ORDER BY s.pickupWindowStart ASC")
    List<Shipment> findAllPendingCandidates();

    /**
     * Loads shipper eagerly to avoid N+1 in list responses.
     */
    @Query("SELECT s FROM Shipment s JOIN FETCH s.shipper WHERE s.id = :id")
    Optional<Shipment> findByIdWithShipper(@Param("id") UUID id);

    boolean existsByReferenceNumber(String referenceNumber);
}
