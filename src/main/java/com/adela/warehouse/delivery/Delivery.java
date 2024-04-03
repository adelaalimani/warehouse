package com.adela.warehouse.delivery;

import com.adela.warehouse.order.Order;
import com.adela.warehouse.truck.Truck;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Entity
public class Delivery {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private LocalDate scheduledDate;

    @OneToMany(mappedBy = "delivery")
    private List<Order> orders;

    @OneToMany(mappedBy = "delivery", fetch = FetchType.LAZY)
    private List<Truck> trucks;
}
