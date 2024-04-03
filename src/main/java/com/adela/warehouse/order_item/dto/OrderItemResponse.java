package com.adela.warehouse.order_item.dto;

import com.adela.warehouse.inventoty_item.dto.InventoryItemResponse;
import lombok.Data;

@Data
public class OrderItemResponse {

    private Long orderItemId;
    private int requestedQuantity;
    private InventoryItemResponse inventoryItem;
}
