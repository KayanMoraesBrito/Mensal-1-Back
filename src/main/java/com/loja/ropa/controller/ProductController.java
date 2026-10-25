package com.loja.ropa.controller;

import com.loja.ropa.dto.ProductCreateDTO;
import com.loja.ropa.dto.ProductDTO;
import com.loja.ropa.dto.ProductUpdateDTO;
import com.loja.ropa.dto.ProductStockAdjustmentRequest;
import com.loja.ropa.dto.ProductStockMovementResponse;
import com.loja.ropa.service.ProductService;
import com.loja.ropa.service.ProductStockService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Produtos", description = "Operações de produtos")
@RestController
@RequestMapping("/products")
public class ProductController {

    private final ProductService service;
    private final ProductStockService stockService;

    public ProductController(ProductService service, ProductStockService stockService) {
        this.service = service;
        this.stockService = stockService;
    }

    @Operation(summary = "Listar produtos")
    @GetMapping
    public ResponseEntity<List<ProductDTO>> listar() {
        return ResponseEntity.ok(service.findAll());
    }

    @Operation(summary = "Buscar produto por ID")
    @GetMapping("/{id}")
    public ResponseEntity<ProductDTO> buscar(@PathVariable Long id) {
        return ResponseEntity.ok(service.findById(id));
    }

    @Operation(summary = "Cadastrar produto")
    @PostMapping
    public ResponseEntity<ProductDTO> criar(
            @Valid @RequestBody ProductCreateDTO dto,
            @AuthenticationPrincipal Jwt jwt) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(service.create(dto, jwt.getSubject()));
    }

    @Operation(summary = "Atualizar produto")
    @PutMapping("/{id}")
    public ResponseEntity<ProductDTO> atualizar(
            @PathVariable Long id,
            @Valid @RequestBody ProductUpdateDTO dto,
            @AuthenticationPrincipal Jwt jwt) {

        return ResponseEntity.ok(service.update(id, dto, jwt.getSubject()));
    }

    @Operation(summary = "Ajustar o estoque de um produto")
    @PatchMapping("/{id}/stock")
    public ResponseEntity<ProductStockMovementResponse> ajustarEstoque(
            @PathVariable Long id,
            @Valid @RequestBody ProductStockAdjustmentRequest request,
            @AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.ok(stockService.adjust(id, request, jwt.getSubject()));
    }

    @Operation(summary = "Consultar o histórico de estoque de um produto")
    @GetMapping("/{id}/stock-movements")
    public ResponseEntity<List<ProductStockMovementResponse>> historicoEstoque(@PathVariable Long id) {
        return ResponseEntity.ok(stockService.history(id));
    }

    @Operation(summary = "Excluir produto")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
