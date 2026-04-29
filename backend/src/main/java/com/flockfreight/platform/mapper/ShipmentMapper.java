package com.flockfreight.platform.mapper;

import com.flockfreight.platform.domain.Location;
import com.flockfreight.platform.domain.Shipment;
import com.flockfreight.platform.domain.ShipmentPool;
import com.flockfreight.platform.dto.response.PoolResponse;
import com.flockfreight.platform.dto.response.ShipmentResponse;
import org.mapstruct.*;

import java.util.List;
import java.util.stream.Collectors;

/**
 * MapStruct mapper converts domain entities to API response DTOs.
 * Keeps mapping logic out of services and controllers.
 */
@Mapper(componentModel = "spring")
public interface ShipmentMapper {

    @Mapping(source = "shipper.id",   target = "shipperId")
    @Mapping(source = "shipper.name", target = "shipperName")
    @Mapping(source = "origin",       target = "origin")
    @Mapping(source = "destination",  target = "destination")
    @Mapping(target = "poolCode",     ignore = true)
    ShipmentResponse toResponse(Shipment shipment);

    ShipmentResponse.LocationDto toLocationDto(Location location);

    default List<ShipmentResponse> toResponseList(List<Shipment> shipments) {
        return shipments.stream().map(this::toResponse).collect(Collectors.toList());
    }

    @Mapping(source = "carrier.name",     target = "carrierName")
    @Mapping(source = "carrier.mcNumber", target = "carrierMcNumber")
    @Mapping(source = "shipments",        target = "shipments")
    @Mapping(expression = "java(pool.getShipments().size())", target = "shipmentCount")
    PoolResponse toPoolResponse(ShipmentPool pool);

    @AfterMapping
    default void enrichShipmentWithPoolCode(@MappingTarget ShipmentResponse response,
                                             Shipment shipment) {
        // Pool code is added by the controller layer if needed
    }
}
