package com.tituslamb.inventory.dto;

import com.tituslamb.inventory.model.MovementType;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record MovementRequest(
    @NotNull(message = "Type is required") MovementType type,
    int quantity,
    @Size(max = 255) String note
) {}