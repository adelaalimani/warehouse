package com.adela.warehouse.order;

import com.adela.warehouse.delivery.Delivery;
import com.adela.warehouse.order_item.OrderItem;
import com.adela.warehouse.user.User;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Getter
@Setter
@EqualsAndHashCode
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Entity
@Table(name = "_order")
public class Order {

    @Id
    private UUID orderNumber;

   private LocalDate submittedDate;

    private LocalDate deadlineDate;

    @Enumerated(EnumType.STRING)
    private OrderStatus status;

    private String reason;

    @OneToMany(mappedBy = "order",fetch = FetchType.EAGER, orphanRemoval = true)
    private List<OrderItem> items;

    @ManyToOne
    @JoinColumn(name = "delivery_id")
    private Delivery delivery;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "user_id")
    private User user;

    @PrePersist
    private void generateOrderNumber(){
        setOrderNumber(UUID.randomUUID());
    }

}
