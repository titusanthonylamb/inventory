package com.tituslamb.inventory.dto;

import com.tituslamb.inventory.model.Item;

public record ItemResponse(
    Long id, String name, String sku, String unit,
    int quantityOnHand, int reorderThreshold, boolean lowStock,
    Long categoryId, String categoryName
) {
    public static ItemResponse from(Item i) {
        return new ItemResponse(
            i.getId(), i.getName(), i.getSku(), i.getUnit(),
            i.getQuantityOnHand(), i.getReorderThreshold(), i.isLowStock(),
            i.getCategory().getId(), i.getCategory().getName());
    }
}
