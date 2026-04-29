package com.flockfreight.platform.domain;

import jakarta.persistence.Embeddable;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * Embeddable value object representing a geographic location.
 * Used as both origin and destination within a Shipment.
 */
@Embeddable
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Location {

    @NotBlank
    private String address;

    @NotBlank
    private String city;

    @NotBlank
    private String state;

    @NotBlank
    private String zip;

    private BigDecimal lat;
    private BigDecimal lon;

    /**
     * Haversine distance in miles between two locations.
     * Returns Double.MAX_VALUE when coordinates are missing — callers that treat
     * missing coordinates as compatible should check for this sentinel value.
     */
    public double distanceMilesTo(Location other) {
        if (this.lat == null || this.lon == null || other.lat == null || other.lon == null) {
            return Double.MAX_VALUE; // sentinel — caller decides how to handle
        }
        final double R = 3958.8; // Earth radius in miles
        double lat1 = Math.toRadians(this.lat.doubleValue());
        double lat2 = Math.toRadians(other.lat.doubleValue());
        double dLat = Math.toRadians(other.lat.doubleValue() - this.lat.doubleValue());
        double dLon = Math.toRadians(other.lon.doubleValue() - this.lon.doubleValue());

        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(lat1) * Math.cos(lat2)
                * Math.sin(dLon / 2) * Math.sin(dLon / 2);

        return R * 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
    }
}
