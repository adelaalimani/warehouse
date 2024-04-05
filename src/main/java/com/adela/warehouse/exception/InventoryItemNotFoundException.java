package com.adela.warehouse.exception;

public class InventoryItemNotFoundException extends RuntimeException{

    public InventoryItemNotFoundException(Long itemId) {
        super("Inventory Item with id: " + itemId + " not found");
    }
}
