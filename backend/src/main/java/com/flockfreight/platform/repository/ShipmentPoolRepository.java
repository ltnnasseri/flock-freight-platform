package com.flockfreight.platform.repository;

import com.flockfreight.platform.domain.ShipmentPool;
import com.flockfreight.platform.domain.enums.PoolStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ShipmentPoolRepository extends JpaRepository<ShipmentPool, UUID> {

    Optional<ShipmentPool> findByPoolCode(String poolCode);

    List<ShipmentPool> findByStatus(PoolStatus status);

    /**
     * Loads pools in FORMING status with their shipments eagerly.
     * Used when evaluating fit for a new shipment candidate.
     */
    @Query("""
            SELECT DISTINCT p FROM ShipmentPool p
            LEFT JOIN FETCH p.shipments
            WHERE p.status = 'FORMING'
            """)
    List<ShipmentPool> findFormingPoolsWithShipments();

    @Query("""
            SELECT p FROM ShipmentPool p
            JOIN FETCH p.shipments s
            WHERE s.id = :shipmentId
            """)
    Optional<ShipmentPool> findByShipmentId(@Param("shipmentId") UUID shipmentId);
}
