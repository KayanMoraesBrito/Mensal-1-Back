package com.loja.ropa.controller;

import com.loja.ropa.dto.ProductCreateDTO;
import com.loja.ropa.dto.ProductDTO;
import com.loja.ropa.dto.ProductStockAdjustmentRequest;
import com.loja.ropa.dto.ProductStockMovementResponse;
import com.loja.ropa.dto.ProductUpdateDTO;
import com.loja.ropa.model.StockMovementType;
import com.loja.ropa.service.ProductService;
import com.loja.ropa.service.ProductStockService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.security.oauth2.jwt.Jwt;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ProductControllerTest {

    private ProductService productService;
    private ProductStockService stockService;
    private ProductController controller;
    private final Jwt jwt = Jwt.withTokenValue("test-token")
            .header("alg", "none")
            .subject("employee@example.com")
            .build();

    @BeforeEach
    void setUp() {
        productService = mock(ProductService.class);
        stockService = mock(ProductStockService.class);
        controller = new ProductController(productService, stockService);
    }

    @Test
    void listarReturnsProducts() {
        when(productService.findAll()).thenReturn(List.of(product()));

        assertEquals(1, controller.listar().getBody().size());
    }

    @Test
    void buscarReturnsProduct() {
        when(productService.findById(1L)).thenReturn(product());

        assertEquals(1L, controller.buscar(1L).getBody().id());
    }

    @Test
    void criarReturnsCreatedAndUsesJwtSubject() {
        ProductCreateDTO request = new ProductCreateDTO(
                "Camisa", "Roupas", "M", new BigDecimal("49.90"), 2, null, null);
        when(productService.create(request, "employee@example.com")).thenReturn(product());

        assertEquals(HttpStatus.CREATED, controller.criar(request, jwt).getStatusCode());
        verify(productService).create(request, "employee@example.com");
    }

    @Test
    void atualizarReturnsUpdatedProductAndUsesJwtSubject() {
        ProductUpdateDTO request = new ProductUpdateDTO(
                "Camisa", "Roupas", "M", new BigDecimal("49.90"), 2, null, null);
        when(productService.update(1L, request, "employee@example.com")).thenReturn(product());

        assertEquals(1L, controller.atualizar(1L, request, jwt).getBody().id());
        verify(productService).update(1L, request, "employee@example.com");
    }

    @Test
    void ajustarEstoqueDelegatesRequestAndJwtSubject() {
        ProductStockAdjustmentRequest request = new ProductStockAdjustmentRequest(StockMovementType.IN, 2, "entrada");
        ProductStockMovementResponse response = movement();
        when(stockService.adjust(1L, request, "employee@example.com")).thenReturn(response);

        assertEquals(response, controller.ajustarEstoque(1L, request, jwt).getBody());
    }

    @Test
    void historicoEstoqueReturnsMovementList() {
        when(stockService.history(1L)).thenReturn(List.of(movement()));

        assertEquals(1, controller.historicoEstoque(1L).getBody().size());
    }

    @Test
    void excluirReturnsNoContentAndDeletesProduct() {
        assertEquals(HttpStatus.NO_CONTENT, controller.excluir(1L).getStatusCode());
        verify(productService).delete(1L);
    }

    private ProductDTO product() {
        return new ProductDTO(1L, "Camisa", "Roupas", "M", new BigDecimal("49.90"), 2, null, null);
    }

    private ProductStockMovementResponse movement() {
        return new ProductStockMovementResponse(1L, 1L, StockMovementType.IN, 2, 2,
                "entrada", "employee@example.com", LocalDateTime.now());
    }
}
