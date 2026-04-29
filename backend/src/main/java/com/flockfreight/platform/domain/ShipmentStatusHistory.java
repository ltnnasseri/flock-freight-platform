package com.flockfreight.platform.domain;

import jakarta.persistence.*;
import lombok.*;

import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "shipment_status_history")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ShipmentStatusHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "shipment_id", nullable = false)
    private Shipment shipment;

    @Column(name = "previous_status")
    private String previousStatus;

    @Column(name = "new_status", nullable = false)
    private String newStatus;

    @Column(name = "changed_by")
    private String changedBy;

    private String notes;

    @Column(name = "changed_at", nullable = false)
    @Builder.Default
    private OffsetDateTime changedAt = OffsetDateTime.now();
}
