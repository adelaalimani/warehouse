package com.adela.warehouse.inventoty_item.dto;

import lombok.Data;

@Data
public class InventoryItemResponse {

    private Long id;

    private String name;

    private int quantity;

    private Double unitPrice;

    private Double packageVolume;
}
