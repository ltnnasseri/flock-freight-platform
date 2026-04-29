package com.flockfreight.platform.domain;

import com.flockfreight.platform.domain.enums.ShipmentStatus;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

/**
 * Core aggregate root representing a single freight shipment.
 * A shipment transitions through well-defined statuses via ShipmentStatus#canTransitionTo.
 */
@Entity
@Table(name = "shipments", indexes = {
        @Index(name = "idx_shipments_status", columnList = "status"),
        @Index(name = "idx_shipments_pickup_window", columnList = "pickup_window_start,pickup_window_end")
})
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class Shipment {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @EqualsAndHashCode.Include
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "shipper_id", nullable = false)
    private Shipper shipper;

    @NotBlank
    @Column(name = "reference_number", nullable = false, unique = true)
    private String referenceNumber;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private ShipmentStatus status = ShipmentStatus.PENDING;

    // Origin and destination stored as embedded value objects
    @Embedded
    @AttributeOverrides({
            @AttributeOverride(name = "address",  column = @Column(name = "origin_address")),
            @AttributeOverride(name = "city",     column = @Column(name = "origin_city")),
            @AttributeOverride(name = "state",    column = @Column(name = "origin_state")),
            @AttributeOverride(name = "zip",      column = @Column(name = "origin_zip")),
            @AttributeOverride(name = "lat",      column = @Column(name = "origin_lat")),
            @AttributeOverride(name = "lon",      column = @Column(name = "origin_lon"))
    })
    @NotNull
    private Location origin;

    @Embedded
    @AttributeOverrides({
            @AttributeOverride(name = "address",  column = @Column(name = "dest_address")),
            @AttributeOverride(name = "city",     column = @Column(name = "dest_city")),
            @AttributeOverride(name = "state",    column = @Column(name = "dest_state")),
            @AttributeOverride(name = "zip",      column = @Column(name = "dest_zip")),
            @AttributeOverride(name = "lat",      column = @Column(name = "dest_lat")),
            @AttributeOverride(name = "lon",      column = @Column(name = "dest_lon"))
    })
    @NotNull
    private Location destination;

    @Positive
    @Column(name = "weight_lbs", nullable = false)
    private BigDecimal weightLbs;

    @Column(name = "linear_feet")
    private BigDecimal linearFeet;

    @Column(name = "pallet_count")
    private Integer palletCount;

    @Column(name = "commodity_type")
    private String commodityType;

    @Column(nullable = false)
    @Builder.Default
    private boolean hazmat = false;

    @Column(name = "temperature_controlled", nullable = false)
    @Builder.Default
    private boolean temperatureControlled = false;

    @NotNull
    @Column(name = "pickup_window_start", nullable = false)
    private OffsetDateTime pickupWindowStart;

    @NotNull
    @Column(name = "pickup_window_end", nullable = false)
    private OffsetDateTime pickupWindowEnd;

    @NotNull
    @Column(name = "delivery_window_start", nullable = false)
    private OffsetDateTime deliveryWindowStart;

    @NotNull
    @Column(name = "delivery_window_end", nullable = false)
    private OffsetDateTime deliveryWindowEnd;

    @Column(name = "quoted_rate_cents")
    private Long quotedRateCents;

    @Column(name = "final_rate_cents")
    private Long finalRateCents;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private OffsetDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private OffsetDateTime updatedAt;

    /**
     * Transitions the shipment to the new status after validating the transition.
     * Throws IllegalStateException for invalid transitions — callers should
     * catch and convert to appropriate HTTP/gRPC errors.
     */
    public void transitionTo(ShipmentStatus newStatus) {
        if (!this.status.canTransitionTo(newStatus)) {
            throw new IllegalStateException(
                    String.format("Cannot transition shipment %s from %s to %s", id, this.status, newStatus));
        }
        this.status = newStatus;
    }

    /** Lane key used by pooling to group geographically compatible shipments. */
    public String getLaneKey() {
        return origin.getZip().substring(0, 3) + "-" + destination.getZip().substring(0, 3);
    }
}
