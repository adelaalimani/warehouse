package com.adela.warehouse.order;

import com.adela.warehouse.order.dto.OrderRequest;
import com.adela.warehouse.order.dto.OrderResponse;
import com.adela.warehouse.order.dto.OrderWithItemsResponse;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

import static com.adela.warehouse.order.OrderStatus.APPROVED;
import static com.adela.warehouse.order.OrderStatus.DECLINED;

@RestController
@RequestMapping("/api/v1/warehouse")
public class WarehouseController {

    private static final Logger LOGGER = LogManager.getLogger(WarehouseController.class);

    private final OrderService orderService;

    public WarehouseController(OrderService orderService) {
        this.orderService = orderService;
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<List<OrderResponse>> findAllWarehouseOrdersByStatus(@PathVariable("status")
                                                                              OrderStatus status){
        return new ResponseEntity<>(orderService.findAllWarehouseOrdersByStatus(status), HttpStatus.OK);
    }

    @GetMapping("/{id}")
    public ResponseEntity<OrderWithItemsResponse> findOrderInWarehouse(@PathVariable("id")
                                                                                 UUID orderNumber){
        return new ResponseEntity<>(orderService.findOrderInWarehouse(orderNumber), HttpStatus.OK);
    }

    @PutMapping("/{id}")
    public ResponseEntity<OrderResponse> approveOrDeclineAnOrder(@PathVariable("id") UUID orderNumber,
                                                                 @RequestBody OrderRequest request){

        if (request.getStatus() != APPROVED && request.getStatus() != DECLINED){
            LOGGER.error("Invalid status transition. Requested status: {}", request.getStatus());
            throw new IllegalStateException("At this point you can only change status to be accepted or declined");
        }
        return new ResponseEntity<>(orderService.approveOrDeclineAnOrder(orderNumber, request),
                HttpStatus.ACCEPTED);
    }
}
