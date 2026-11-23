package com.tituslamb.inventory.dto;

import com.tituslamb.inventory.model.Category;

public record CategoryResponse(Long id, String name) {
    public static CategoryResponse from(Category c) {
        return new CategoryResponse(c.getId(), c.getName());
    }
}
