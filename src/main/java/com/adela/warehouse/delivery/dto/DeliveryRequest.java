package com.adela.warehouse.delivery.dto;

import lombok.Data;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Data
public class DeliveryRequest {

    private LocalDate scheduledDate;
    private List<UUID> orderIds;
    private List<Long> truckIds;
}
