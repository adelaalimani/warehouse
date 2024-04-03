package com.adela.warehouse.truck;

import com.adela.warehouse.delivery.Delivery;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Entity
public class Truck {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true)
    private String chassisNumber;

    @Column(unique = true)
    private String licensePlate;

    private Double containerVolume;

    @ManyToOne
    @JoinColumn(name = "delivery_id")
    private Delivery delivery;
}
