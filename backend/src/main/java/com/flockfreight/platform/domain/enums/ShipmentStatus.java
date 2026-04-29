package com.flockfreight.platform.domain.enums;

/**
 * Lifecycle states of a shipment.
 * Transitions: PENDING → POOLING → POOLED → ASSIGNED → PICKED_UP → IN_TRANSIT → DELIVERED
 * Any state → CANCELLED
 */
public enum ShipmentStatus {
    PENDING,
    POOLING,
    POOLED,
    ASSIGNED,
    PICKED_UP,
    IN_TRANSIT,
    DELIVERED,
    CANCELLED;

    public boolean isTerminal() {
        return this == DELIVERED || this == CANCELLED;
    }

    public boolean canTransitionTo(ShipmentStatus next) {
        return switch (this) {
            case PENDING    -> next == POOLING   || next == CANCELLED;
            case POOLING    -> next == POOLED    || next == PENDING || next == CANCELLED;
            case POOLED     -> next == ASSIGNED  || next == POOLING || next == CANCELLED;
            case ASSIGNED   -> next == PICKED_UP || next == CANCELLED;
            case PICKED_UP  -> next == IN_TRANSIT;
            case IN_TRANSIT -> next == DELIVERED;
            default         -> false;
        };
    }
}
