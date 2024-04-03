package com.adela.warehouse.order.dto;

import lombok.Data;

@Data
public class OrderItemWithIdRequest {

    private Long orderItemId;
    private int requestedQuantity;
}
