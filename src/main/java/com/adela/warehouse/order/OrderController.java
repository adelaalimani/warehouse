package com.adela.warehouse.order;

import com.adela.warehouse.order.dto.OrderItemWithIdRequest;
import com.adela.warehouse.order.dto.OrderRequest;
import com.adela.warehouse.order.dto.OrderWithItemsResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/order")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping
    public ResponseEntity<OrderWithItemsResponse> createOrderWithItems(@RequestBody OrderRequest request){

        return new ResponseEntity<>(orderService.createOrderWithItems(request), HttpStatus.CREATED);
    }

    @PutMapping("/update/{id}")
    public ResponseEntity<OrderWithItemsResponse> addItemsFromASpecificOrder(@PathVariable("id") UUID orderId,
                                                                             @RequestBody OrderRequest request){
        return new ResponseEntity<>(orderService.addItemsFromASpecificOrder(orderId, request),
                HttpStatus.ACCEPTED);
    }

    @PutMapping("/modify/{id}")
    public ResponseEntity<OrderWithItemsResponse> modifyRequestedNumberForOrderItems(@PathVariable("id") UUID orderId,
                                                                                     @RequestBody List<OrderItemWithIdRequest> orderItemsRequest){
        return new ResponseEntity<>(orderService.modifyRequestedNumberForOrderItems(orderId, orderItemsRequest),
                HttpStatus.ACCEPTED);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<OrderWithItemsResponse>deleteOrderItemsForSpecificOrder(@PathVariable("id") UUID orderName,
                                                                                  @RequestBody List<Long> orderItemIds){
        return new ResponseEntity<>(orderService.deleteOrderItemsForSpecificOrder(orderName, orderItemIds),
                HttpStatus.ACCEPTED);
    }

    @PutMapping("/cancel/{id}")
    public ResponseEntity<OrderWithItemsResponse> cancelOrder(@PathVariable("id") UUID orderName){
        return new ResponseEntity<>(orderService.cancelOrder(orderName), HttpStatus.ACCEPTED);
    }

    @PutMapping("/submit/{id}")
    public ResponseEntity<OrderWithItemsResponse> submitOrder(@PathVariable("id") UUID orderName){

        return new ResponseEntity<>(orderService.submitOrder(orderName), HttpStatus.ACCEPTED);
    }

    @GetMapping("/{status}")
    public ResponseEntity<List<OrderWithItemsResponse>> fetchOrdersByStatus(@PathVariable("status")
                                                                   OrderStatus status){
        return new ResponseEntity<>(orderService.fetchOrdersByStatus(status), HttpStatus.OK);
    }

    @PutMapping("/update-deadline/{id}/{deadlineDate}")
    public ResponseEntity<?> updateDeadlineDate(@PathVariable("id") UUID orderNumber,
                                                @PathVariable("deadlineDate") LocalDate deadlineDate){
        orderService.updateDeadlineDate(orderNumber, deadlineDate);
        return new ResponseEntity<>(HttpStatus.ACCEPTED);
    }

}
