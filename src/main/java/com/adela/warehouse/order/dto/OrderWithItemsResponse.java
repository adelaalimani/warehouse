package com.adela.warehouse.order.dto;

import com.adela.warehouse.order.OrderStatus;
import com.adela.warehouse.order_item.dto.OrderItemResponse;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Data
public class OrderWithItemsResponse {

    private UUID orderNumber;
    private LocalDate submittedDate;
    private LocalDate deadlineDate;
    private OrderStatus status;
    private String reason;

    private List<OrderItemResponse> items;

}
