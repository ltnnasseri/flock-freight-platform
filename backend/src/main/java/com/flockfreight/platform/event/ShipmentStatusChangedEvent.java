package com.flockfreight.platform.event;

import com.flockfreight.platform.domain.enums.ShipmentStatus;
import lombok.Getter;
import org.springframework.context.ApplicationEvent;

import java.util.UUID;

/**
 * Domain event published when a shipment transitions to a new status.
 *
 * Design Pattern: Observer (via Spring's ApplicationEvent)
 * - Decouples the status-change producer (ShipmentService) from consumers
 *   (audit logging, notifications, pooling triggers) — they react without
 *   ShipmentService needing direct knowledge of them.
 */
@Getter
public class ShipmentStatusChangedEvent extends ApplicationEvent {

    private final UUID shipmentId;
    private final ShipmentStatus previousStatus;
    private final ShipmentStatus newStatus;
    private final String changedBy;

    public ShipmentStatusChangedEvent(Object source, UUID shipmentId,
                                       ShipmentStatus previousStatus,
                                       ShipmentStatus newStatus,
                                       String changedBy) {
        super(source);
        this.shipmentId = shipmentId;
        this.previousStatus = previousStatus;
        this.newStatus = newStatus;
        this.changedBy = changedBy;
    }
}
