package com.adela.warehouse.order_item.dto;

import lombok.Data;

@Data
public class OrderItemRequest {

    private Long inventoryItemId;

    private int requestedQuantity;
}
