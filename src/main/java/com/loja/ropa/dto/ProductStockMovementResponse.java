package com.loja.ropa.dto;

import com.loja.ropa.model.StockMovementType;

import java.time.LocalDateTime;

public record ProductStockMovementResponse(
        Long id,
        Long productId,
        StockMovementType type,
        Integer quantity,
        Integer stockAfter,
        String reason,
        String employeeEmail,
        LocalDateTime createdAt
) {
}
