package com.flockfreight.platform.domain.enums;

public enum PoolingStrategy {
    GEOGRAPHIC,         // Prioritize geographic proximity of lanes
    WEIGHT_OPTIMIZED,   // Maximize truck capacity utilization
    TIME_SENSITIVE      // Prioritize tight delivery windows
}
