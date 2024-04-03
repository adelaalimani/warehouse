package com.adela.warehouse.inventoty_item;

import com.adela.warehouse.order_item.OrderItem;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Entity
public class InventoryItem {

    @Id
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;

    private String name;

    private int quantity;

    private Double unitPrice;

    private Double packageVolume;

    @OneToMany(mappedBy = "inventoryItem", fetch = FetchType.EAGER, orphanRemoval = true)
    private List<OrderItem> items;

}
