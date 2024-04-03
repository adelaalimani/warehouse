package com.adela.warehouse.inventoty_item;

import com.adela.warehouse.inventoty_item.dto.InventoryItemRequest;
import com.adela.warehouse.inventoty_item.dto.InventoryItemResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/item-warehouse")
public class InventoryItemController {

    private final InventoryItemService service;

    public InventoryItemController(InventoryItemService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<InventoryItemResponse> createInventoryItem(@RequestBody InventoryItemRequest request){
        return new ResponseEntity<>(service.createInventoryItem(request), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<InventoryItemResponse> updateInventoryItem(@PathVariable("id") Long inventoryItemId,
                                                                     @RequestBody InventoryItemRequest request){
        return new ResponseEntity<>(service.updateInventoryItem(inventoryItemId, request), HttpStatus.ACCEPTED);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteInventoryItemById(@PathVariable("id") Long inventoryItemId){
        service.deleteInventoryItemById(inventoryItemId);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    @GetMapping
    public ResponseEntity<List<InventoryItemResponse>> findAllInventoryItems(){
        return new ResponseEntity<>(service.findAllInventoryItems(), HttpStatus.OK);
    }

    @GetMapping("/{id}")
    public ResponseEntity<InventoryItemResponse> findInventoryItem(@PathVariable("id") Long inventoryItemId){
        return new ResponseEntity<>(service.findInventoryItem(inventoryItemId), HttpStatus.OK);
    }

}
