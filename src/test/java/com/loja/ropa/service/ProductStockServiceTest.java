package com.loja.ropa.service;

import com.loja.ropa.dto.ProductStockAdjustmentRequest;
import com.loja.ropa.dto.ProductStockMovementResponse;
import com.loja.ropa.exception.ResourceNotFoundException;
import com.loja.ropa.model.Product;
import com.loja.ropa.model.ProductStockMovement;
import com.loja.ropa.model.StockMovementType;
import com.loja.ropa.repository.ProductRepository;
import com.loja.ropa.repository.ProductStockMovementRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductStockServiceTest {

    @Mock
    private ProductRepository productRepository;

    @Mock
    private ProductStockMovementRepository movementRepository;

    @InjectMocks
    private ProductStockService service;

    @Test
    void adjustIncreasesStockAndStoresMovement() {
        Product product = product(10);
        when(productRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(product));
        when(productRepository.save(product)).thenReturn(product);
        persistMovementWithId();

        ProductStockMovementResponse result = service.adjust(1L,
                new ProductStockAdjustmentRequest(StockMovementType.IN, 4, " reposição "),
                "employee@example.com");

        assertEquals(14, product.getStock());
        assertEquals(14, result.stockAfter());
        assertEquals("reposição", result.reason());
        assertEquals("employee@example.com", result.employeeEmail());
    }

    @Test
    void adjustDecreasesStock() {
        Product product = product(10);
        when(productRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(product));
        when(productRepository.save(product)).thenReturn(product);
        persistMovementWithId();

        ProductStockMovementResponse result = service.adjust(1L,
                new ProductStockAdjustmentRequest(StockMovementType.OUT, 3, null),
                "employee@example.com");

        assertEquals(7, product.getStock());
        assertEquals(StockMovementType.OUT, result.type());
        assertNull(result.reason());
    }

    @Test
    void adjustRejectsOutgoingMovementAboveAvailableStock() {
        Product product = product(2);
        when(productRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(product));

        ResponseStatusException error = assertThrows(ResponseStatusException.class,
                () -> service.adjust(1L,
                        new ProductStockAdjustmentRequest(StockMovementType.OUT, 3, "venda"),
                        "employee@example.com"));

        assertEquals(HttpStatus.CONFLICT, error.getStatusCode());
        verify(productRepository, never()).save(any());
        verifyNoInteractions(movementRepository);
    }

    @Test
    void adjustRejectsIntegerOverflow() {
        Product product = product(Integer.MAX_VALUE);
        when(productRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(product));

        ResponseStatusException error = assertThrows(ResponseStatusException.class,
                () -> service.adjust(1L,
                        new ProductStockAdjustmentRequest(StockMovementType.IN, 1, null),
                        "employee@example.com"));

        assertEquals(HttpStatus.BAD_REQUEST, error.getStatusCode());
        verify(productRepository, never()).save(any());
    }

    @Test
    void adjustThrowsWhenProductDoesNotExist() {
        when(productRepository.findByIdForUpdate(404L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> service.adjust(404L,
                        new ProductStockAdjustmentRequest(StockMovementType.IN, 1, null),
                        "employee@example.com"));
    }

    @Test
    void historyReturnsNewestMovementsForExistingProduct() {
        ProductStockMovement movement = movement(product(6), StockMovementType.IN, 2, "reposição");
        when(productRepository.existsById(1L)).thenReturn(true);
        when(movementRepository.findByProductIdOrderByCreatedAtDescIdDesc(1L))
                .thenReturn(List.of(movement));

        List<ProductStockMovementResponse> history = service.history(1L);

        assertEquals(1, history.size());
        assertEquals(StockMovementType.IN, history.get(0).type());
        assertEquals(6, history.get(0).stockAfter());
        assertEquals("reposição", history.get(0).reason());
    }

    @Test
    void historyReturnsEmptyListWhenProductHasNoMovements() {
        when(productRepository.existsById(1L)).thenReturn(true);
        when(movementRepository.findByProductIdOrderByCreatedAtDescIdDesc(1L)).thenReturn(List.of());

        assertTrue(service.history(1L).isEmpty());
    }

    @Test
    void historyThrowsWhenProductDoesNotExist() {
        when(productRepository.existsById(404L)).thenReturn(false);

        assertThrows(ResourceNotFoundException.class, () -> service.history(404L));
        verifyNoInteractions(movementRepository);
    }

    @Test
    void registrarMovimentacaoTrimsNonblankReason() {
        persistMovementWithId();

        ProductStockMovementResponse result = service.registrarMovimentacao(
                product(4), StockMovementType.OUT, 1, "  ajuste  ", "employee@example.com");

        assertEquals("ajuste", result.reason());
        assertNotNull(result.createdAt());
    }

    private void persistMovementWithId() {
        when(movementRepository.save(any(ProductStockMovement.class))).thenAnswer(invocation -> {
            ProductStockMovement movement = invocation.getArgument(0);
            movement.setId(12L);
            movement.setCreatedAt(LocalDateTime.now());
            return movement;
        });
    }

    private ProductStockMovement movement(Product product, StockMovementType type, int quantity, String reason) {
        ProductStockMovement movement = new ProductStockMovement();
        movement.setId(12L);
        movement.setProduct(product);
        movement.setType(type);
        movement.setQuantity(quantity);
        movement.setStockAfter(product.getStock());
        movement.setReason(reason);
        movement.setEmployeeEmail("employee@example.com");
        movement.setCreatedAt(LocalDateTime.now());
        return movement;
    }

    private Product product(int stock) {
        return Product.builder()
                .id(1L)
                .name("Camisa")
                .category("Roupas")
                .size("M")
                .price(new BigDecimal("49.90"))
                .stock(stock)
                .build();
    }
}
