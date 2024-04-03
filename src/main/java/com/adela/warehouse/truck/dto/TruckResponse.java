package com.adela.warehouse.truck.dto;

import lombok.Data;

@Data
public class TruckResponse {

    private String chassisNumber;

    private String licensePlate;

    private Double containerVolume;
}
