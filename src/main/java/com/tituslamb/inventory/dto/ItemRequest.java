package com.tituslamb.inventory.dto;

import jakarta.validation.constraints.*;

public record ItemRequest(
    @NotBlank(message = "Name is required") @Size(max = 100) String name,
    @NotBlank(message = "SKU is required") @Size(max = 50) String sku,
    @NotBlank(message = "Unit is required") @Size(max = 30) String unit,
    @Min(value = 0, message = "Threshold can't be negative") int reorderThreshold,
    @NotNull(message = "Category is required") Long categoryId
) {}