package com.adela.warehouse.order.dto;

import com.adela.warehouse.order.OrderStatus;
import lombok.Data;


import java.time.LocalDate;
import java.util.UUID;

@Data
public class OrderResponse {

    private UUID orderNumber;
    private LocalDate submittedDate;
    private LocalDate deadlineDate;
    private OrderStatus status;
    private String reason;
}
