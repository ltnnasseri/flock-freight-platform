package com.flockfreight.platform.domain.enums;

public enum PoolStatus {
    FORMING,
    CONFIRMED,
    ASSIGNED,
    IN_TRANSIT,
    COMPLETED,
    DISSOLVED;

    public boolean isActive() {
        return this == FORMING || this == CONFIRMED || this == ASSIGNED || this == IN_TRANSIT;
    }
}
