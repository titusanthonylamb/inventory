package com.tituslamb.inventory.dto;

import com.tituslamb.inventory.model.MovementType;
import com.tituslamb.inventory.model.StockMovement;
import java.time.Instant;

public record MovementResponse(
    Long id, Long itemId, MovementType type,
    int quantityChange, String note, Instant createdAt
) {
    public static MovementResponse from(StockMovement m) {
        return new MovementResponse(
            m.getId(), m.getItem().getId(), m.getType(),
            m.getQuantityChange(), m.getNote(), m.getCreatedAt());
    }
}