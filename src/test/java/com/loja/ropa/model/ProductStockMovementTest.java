package com.loja.ropa.model;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class ProductStockMovementTest {

    @Test
    void prePersistSetsTimestampWhenMissing() {
        ProductStockMovement movement = new ProductStockMovement();

        movement.setCreatedAtIfMissing();

        assertNotNull(movement.getCreatedAt());
    }

    @Test
    void prePersistKeepsExistingTimestamp() {
        ProductStockMovement movement = new ProductStockMovement();
        LocalDateTime timestamp = LocalDateTime.of(2026, 1, 1, 10, 0);
        movement.setCreatedAt(timestamp);

        movement.setCreatedAtIfMissing();

        assertEquals(timestamp, movement.getCreatedAt());
    }
}
