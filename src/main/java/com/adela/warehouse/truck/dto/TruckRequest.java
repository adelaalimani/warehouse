package com.adela.warehouse.truck.dto;

import lombok.Data;

@Data
public class TruckRequest {

    private String chassisNumber;

    private String licensePlate;

    private Double containerVolume;
}
