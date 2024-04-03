package com.adela.warehouse.mapper;

import com.adela.warehouse.delivery.Delivery;
import com.adela.warehouse.delivery.dto.DeliveryResponse;
import com.adela.warehouse.order.Order;
import com.adela.warehouse.truck.Truck;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE, componentModel = "spring")
public interface DeliveryMapper {

    @Mapping(target = "orderIds", source = "orders")
    @Mapping(target = "truckIds", source = "trucks")
    DeliveryResponse deliveryToDeliveryResponse(Delivery delivery);

    default List<UUID> mapOrderIds(List<Order> orders) {
        return orders.stream()
                .map(Order::getOrderNumber)
                .collect(Collectors.toList());
    }

    default List<Long> mapTruckIds(List<Truck> trucks) {
        return trucks.stream()
                .map(Truck::getId)
                .collect(Collectors.toList());
    }
}
