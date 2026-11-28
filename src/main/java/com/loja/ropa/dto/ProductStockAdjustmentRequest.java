package com.loja.ropa.dto;

import com.loja.ropa.model.StockMovementType;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ProductStockAdjustmentRequest(
        @NotNull StockMovementType type,
        @NotNull @Min(1) Integer quantity,
        @Size(max = 500) String reason
) {
}
