package com.loja.ropa.service;

import com.loja.ropa.dto.ProductCreateDTO;
import com.loja.ropa.dto.ProductDTO;
import com.loja.ropa.dto.ProductUpdateDTO;
import com.loja.ropa.exception.ResourceNotFoundException;
import com.loja.ropa.model.Product;
import com.loja.ropa.model.StockMovementType;
import com.loja.ropa.repository.ProductRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository repository;

    @Mock
    private ProductStockService stockService;

    @InjectMocks
    private ProductService service;

    @Test
    void createRecordsInitialStockAndNormalizesBlankOptionalFields() {
        when(repository.save(any(Product.class))).thenAnswer(invocation -> {
            Product product = invocation.getArgument(0);
            product.setId(7L);
            return product;
        });
        ProductCreateDTO request = new ProductCreateDTO(
                "Camisa", "Roupas", "M", new BigDecimal("49.90"), 5, "  ", null);

        ProductDTO result = service.create(request, "employee@example.com");

        assertEquals(7L, result.id());
        assertNull(result.description());
        assertNull(result.imageUrl());
        verify(stockService).registrarMovimentacao(
                any(Product.class), eq(StockMovementType.IN), eq(5),
                eq("Estoque inicial no cadastro."), eq("employee@example.com"));
    }

    @Test
    void createDoesNotRecordMovementWhenInitialStockIsZero() {
        when(repository.save(any(Product.class))).thenAnswer(invocation -> invocation.getArgument(0));
        ProductCreateDTO request = new ProductCreateDTO(
                "Camisa", "Roupas", "M", new BigDecimal("49.90"), 0, " algodão ", " https://img.test/a.jpg ");

        ProductDTO result = service.create(request, "employee@example.com");

        assertEquals("algodão", result.description());
        assertEquals("https://img.test/a.jpg", result.imageUrl());
        verifyNoInteractions(stockService);
    }

    @Test
    void findAllMapsProductsToDtos() {
        when(repository.findAll()).thenReturn(List.of(product(1L, 3)));

        List<ProductDTO> result = service.findAll();

        assertEquals(1, result.size());
        assertEquals("Camisa", result.get(0).name());
        assertEquals(3, result.get(0).stock());
    }

    @Test
    void findByIdReturnsProductDto() {
        when(repository.findById(1L)).thenReturn(Optional.of(product(1L, 3)));

        assertEquals(1L, service.findById(1L).id());
    }

    @Test
    void findByIdThrowsWhenProductDoesNotExist() {
        when(repository.findById(404L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> service.findById(404L));
    }

    @Test
    void updateRecordsStockIncreaseAndTrimsFields() {
        Product existing = product(1L, 3);
        when(repository.findByIdForUpdate(1L)).thenReturn(Optional.of(existing));
        when(repository.save(existing)).thenReturn(existing);
        ProductUpdateDTO request = updateRequest(8, "  descricao  ", "  https://img.test/a.jpg  ");

        ProductDTO result = service.update(1L, request, "employee@example.com");

        assertEquals(8, result.stock());
        assertEquals("descricao", result.description());
        assertEquals("https://img.test/a.jpg", result.imageUrl());
        verify(stockService).registrarMovimentacao(existing, StockMovementType.IN, 5,
                "Alteração pelo formulário de edição.", "employee@example.com");
    }

    @Test
    void updateRecordsStockDecrease() {
        Product existing = product(1L, 8);
        when(repository.findByIdForUpdate(1L)).thenReturn(Optional.of(existing));
        when(repository.save(existing)).thenReturn(existing);

        service.update(1L, updateRequest(3, null, null), "employee@example.com");

        verify(stockService).registrarMovimentacao(existing, StockMovementType.OUT, 5,
                "Alteração pelo formulário de edição.", "employee@example.com");
    }

    @Test
    void updateDoesNotRecordMovementWhenStockIsUnchanged() {
        Product existing = product(1L, 3);
        when(repository.findByIdForUpdate(1L)).thenReturn(Optional.of(existing));
        when(repository.save(existing)).thenReturn(existing);

        service.update(1L, updateRequest(3, null, null), "employee@example.com");

        verifyNoInteractions(stockService);
    }

    @Test
    void updateThrowsWhenProductDoesNotExist() {
        when(repository.findByIdForUpdate(404L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> service.update(404L, updateRequest(3, null, null), "employee@example.com"));
        verify(repository, never()).save(any());
    }

    @Test
    void deleteRemovesExistingProduct() {
        when(repository.existsById(1L)).thenReturn(true);

        service.delete(1L);

        verify(repository).deleteById(1L);
    }

    @Test
    void deleteThrowsWhenProductDoesNotExist() {
        when(repository.existsById(404L)).thenReturn(false);

        assertThrows(ResourceNotFoundException.class, () -> service.delete(404L));
        verify(repository, never()).deleteById(any());
    }

    private Product product(Long id, int stock) {
        return Product.builder()
                .id(id)
                .name("Camisa")
                .category("Roupas")
                .size("M")
                .price(new BigDecimal("49.90"))
                .stock(stock)
                .description("Algodão")
                .imageUrl("https://img.test/camisa.jpg")
                .build();
    }

    private ProductUpdateDTO updateRequest(int stock, String description, String imageUrl) {
        return new ProductUpdateDTO("Camisa", "Roupas", "M", new BigDecimal("49.90"), stock,
                description, imageUrl);
    }
}
