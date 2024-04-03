package com.adela.warehouse.mapper;

import com.adela.warehouse.truck.Truck;
import com.adela.warehouse.truck.dto.TruckRequest;
import com.adela.warehouse.truck.dto.TruckResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE, componentModel = "spring")
public interface TruckMapper {

    TruckResponse truckToTruckResponse(Truck truck);

    @Mapping(target = "id", ignore = true)
    void updateTruckFromRequest(TruckRequest truckRequest, @MappingTarget Truck truck);
    Truck truckRequestToTruck(TruckRequest truckRequest);
}
