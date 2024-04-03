package com.adela.warehouse.mapper;

import com.adela.warehouse.inventoty_item.InventoryItem;
import com.adela.warehouse.inventoty_item.dto.InventoryItemRequest;
import com.adela.warehouse.inventoty_item.dto.InventoryItemResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE, componentModel = "spring")
public interface InventoryItemMapper {

    InventoryItemResponse inventoryItemToInventoryItemResponse(InventoryItem inventoryItem);
    InventoryItem inventoryItemRequestToInventoryItem(InventoryItemRequest request);

    @Mapping(target = "id", ignore = true)
    void updateInventoryItemFromRequest(InventoryItemRequest request, @MappingTarget InventoryItem inventoryItem);
}
