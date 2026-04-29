package com.flockfreight.platform.domain;

import com.flockfreight.platform.domain.enums.PoolStatus;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Aggregate that groups 2-3 Shipments into a single shared truckload.
 * The pooling algorithm populates this entity; carriers are then matched to it.
 */
@Entity
@Table(name = "shipment_pools")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class ShipmentPool {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @EqualsAndHashCode.Include
    private UUID id;

    @Column(name = "pool_code", nullable = false, unique = true)
    private String poolCode;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private PoolStatus status = PoolStatus.FORMING;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "carrier_id")
    private Carrier carrier;

    /**
     * Ordered list of shipments in this pool.
     * Max 3 per Flock's pooling model (typically 2-3).
     */
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "pool_shipments",
            joinColumns = @JoinColumn(name = "pool_id"),
            inverseJoinColumns = @JoinColumn(name = "shipment_id")
    )
    @OrderColumn(name = "position")
    @Builder.Default
    private List<Shipment> shipments = new ArrayList<>();

    @Column(name = "total_weight_lbs")
    private BigDecimal totalWeightLbs;

    /** Composite score 0.0–1.0 representing how efficiently the truck is utilized. */
    @Column(name = "efficiency_score")
    private BigDecimal efficiencyScore;

    @Column(name = "route_distance_miles")
    private BigDecimal routeDistanceMiles;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private OffsetDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private OffsetDateTime updatedAt;

    public boolean canAcceptShipment(BigDecimal maxCapacityLbs) {
        if (shipments.size() >= 3) return false;
        BigDecimal currentWeight = totalWeightLbs != null ? totalWeightLbs : BigDecimal.ZERO;
        return currentWeight.compareTo(maxCapacityLbs) < 0;
    }

    public void recalculateTotalWeight() {
        this.totalWeightLbs = shipments.stream()
                .map(Shipment::getWeightLbs)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
