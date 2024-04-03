package com.adela.warehouse.inventoty_item;

import com.adela.warehouse.inventoty_item.dto.InventoryItemRequest;
import com.adela.warehouse.inventoty_item.dto.InventoryItemResponse;
import com.adela.warehouse.mapper.InventoryItemMapper;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class InventoryItemService {

    private static final Logger LOGGER = LogManager.getLogger(InventoryItemService.class);

    private final InventoryItemRepository inventoryItemRepository;
    private final InventoryItemMapper mapper;

    public InventoryItemService(InventoryItemRepository inventoryItemRepository, InventoryItemMapper mapper) {
        this.inventoryItemRepository = inventoryItemRepository;
        this.mapper = mapper;
    }

    public InventoryItemResponse createInventoryItem(InventoryItemRequest request){
        InventoryItem inventoryItemToCreate = mapper.inventoryItemRequestToInventoryItem(request);
        inventoryItemRepository.save(inventoryItemToCreate);
        LOGGER.info("Inventory item created successfully: {}", inventoryItemToCreate);
        InventoryItemResponse response = mapper.inventoryItemToInventoryItemResponse(inventoryItemToCreate);
        return response;
    }

    public InventoryItemResponse updateInventoryItem(Long inventoryItemId, InventoryItemRequest request){
        InventoryItem itemToUpdate = inventoryItemRepository.findById(inventoryItemId).orElseThrow(
                () ->new IllegalStateException("Inventory item with id: " + inventoryItemId + " does not exist.")
        );
        mapper.updateInventoryItemFromRequest(request,itemToUpdate);

        inventoryItemRepository.save(itemToUpdate);
        LOGGER.info("Inventory item updated successfully {}", itemToUpdate);
        return mapper.inventoryItemToInventoryItemResponse(itemToUpdate);
    }

    public void deleteInventoryItemById(Long inventoryItemId){

        boolean isExistingItem = inventoryItemRepository.existsById(inventoryItemId);
        if (!isExistingItem){
            LOGGER.warn("Inventory item with id {} not found", inventoryItemId);
            throw new IllegalStateException("Inventory Item with id: "+ inventoryItemId + " is not found.");
        }
        inventoryItemRepository.deleteById(inventoryItemId);
        LOGGER.info("Inventory item with id {} deleted successfully", inventoryItemId);
    }

    public List<InventoryItemResponse> findAllInventoryItems(){
        List<InventoryItem> inventoryItems = inventoryItemRepository.findAll();
        List<InventoryItemResponse> inventoryItemsResponse =
                inventoryItems.stream().map(mapper::inventoryItemToInventoryItemResponse).toList();
        return inventoryItemsResponse;
    }

    public InventoryItemResponse findInventoryItem(Long inventoryItemId){
        InventoryItem item = inventoryItemRepository.findById(inventoryItemId)
                .orElseThrow(()-> new IllegalStateException("Inventory Item with id: "+ inventoryItemId + " is not found."));
        return mapper.inventoryItemToInventoryItemResponse(item);
    }
}
