package com.adela.warehouse.order.dto;

import com.adela.warehouse.order.OrderStatus;
import com.adela.warehouse.order_item.dto.OrderItemRequest;
import lombok.*;

import java.util.List;

@Data
public class OrderRequest {

    private List<OrderItemRequest> orderItems;
    private String reason;
    private OrderStatus status;

}
