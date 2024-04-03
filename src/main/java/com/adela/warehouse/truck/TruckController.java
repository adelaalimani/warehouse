package com.adela.warehouse.truck;

import com.adela.warehouse.truck.dto.TruckRequest;
import com.adela.warehouse.truck.dto.TruckResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/truck")
public class TruckController {

    private final TruckService service;

    public TruckController(TruckService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<TruckResponse> createTruck(@RequestBody TruckRequest request){
        return new ResponseEntity<>(service.createTruck(request), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<TruckResponse> updateTruck(@PathVariable("id") Long truckId,
                                                     @RequestBody TruckRequest request){
        return new ResponseEntity<>(service.updateTruck(truckId, request), HttpStatus.ACCEPTED);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteTruckById(@PathVariable("id") Long truckId){
        service.deleteTruckById(truckId);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    @GetMapping("/{id}")
    public ResponseEntity<TruckResponse> findTruckById(@PathVariable("id") Long truckId){
        return new ResponseEntity<>(service.findTruckById(truckId), HttpStatus.OK);
    }

}
