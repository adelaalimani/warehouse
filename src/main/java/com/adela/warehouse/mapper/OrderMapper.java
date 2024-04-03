package com.adela.warehouse.mapper;

import com.adela.warehouse.inventoty_item.InventoryItem;
import com.adela.warehouse.inventoty_item.dto.InventoryItemResponse;
import com.adela.warehouse.order.Order;
import com.adela.warehouse.order.dto.OrderResponse;
import com.adela.warehouse.order.dto.OrderWithItemsResponse;
import com.adela.warehouse.order_item.OrderItem;
import com.adela.warehouse.order_item.dto.OrderItemResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

import java.util.List;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE, componentModel = "spring")
public interface OrderMapper {

    OrderWithItemsResponse orderToOrderWithItemsResponse(Order order);
    OrderResponse orderToOrderResponse(Order order);

    default List<OrderItemResponse> mapOrderItems(List<OrderItem> items) {
        return items.stream()
                .map(this::mapOrderItem)
                .toList();
    }


    @Mapping(target = "orderItemId", source = "id")
    OrderItemResponse mapOrderItem(OrderItem orderItem);

    InventoryItemResponse mapInventoryItem(InventoryItem inventoryItem);

}
