package com.adela.warehouse.delivery;

import com.adela.warehouse.delivery.dto.DeliveryRequest;
import com.adela.warehouse.delivery.dto.DeliveryResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/delivery")
public class DeliveryController {

    private final DeliveryService deliveryService;

    public DeliveryController(DeliveryService deliveryService) {
        this.deliveryService = deliveryService;
    }

    @PostMapping
    public ResponseEntity<DeliveryResponse> scheduleDeliveryForApprovedOrders(@RequestBody DeliveryRequest request){
        return new ResponseEntity<>(deliveryService.scheduleDeliveryForApprovedOrders(request), HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<List<LocalDate>> findAllDaysASpecificOrderCanBeScheduled(@PathVariable("id") UUID orderNumber){
        return new ResponseEntity<>(deliveryService.findAllDaysASpecificOrderCanBeScheduled(orderNumber), HttpStatus.OK);
    }
}
