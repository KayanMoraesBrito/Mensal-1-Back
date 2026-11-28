package com.loja.ropa.service;

import com.loja.ropa.dto.ProductStockAdjustmentRequest;
import com.loja.ropa.dto.ProductStockMovementResponse;
import com.loja.ropa.exception.ResourceNotFoundException;
import com.loja.ropa.model.Product;
import com.loja.ropa.model.ProductStockMovement;
import com.loja.ropa.model.StockMovementType;
import com.loja.ropa.repository.ProductRepository;
import com.loja.ropa.repository.ProductStockMovementRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class ProductStockService {

    private final ProductRepository productRepository;
    private final ProductStockMovementRepository movementRepository;

    public ProductStockService(ProductRepository productRepository,
                               ProductStockMovementRepository movementRepository) {
        this.productRepository = productRepository;
        this.movementRepository = movementRepository;
    }

    @Transactional
    public ProductStockMovementResponse adjust(Long productId,
                                              ProductStockAdjustmentRequest request,
                                              String employeeEmail) {
        Product product = productRepository.findByIdForUpdate(productId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Produto não encontrado com ID: " + productId));

        int currentStock = product.getStock();
        int quantity = request.quantity();
        int newStock;

        if (request.type() == StockMovementType.IN) {
            try {
                newStock = Math.addExact(currentStock, quantity);
            } catch (ArithmeticException ex) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "A quantidade excede o limite de estoque.");
            }
        } else {
            if (quantity > currentStock) {
                throw new ResponseStatusException(HttpStatus.CONFLICT,
                        "Estoque insuficiente para essa saída.");
            }
            newStock = currentStock - quantity;
        }

        product.setStock(newStock);
        Product saved = productRepository.save(product);
        return registrarMovimentacao(saved, request.type(), quantity, request.reason(), employeeEmail);
    }

    @Transactional(readOnly = true)
    public List<ProductStockMovementResponse> history(Long productId) {
        if (!productRepository.existsById(productId)) {
            throw new ResourceNotFoundException("Produto não encontrado com ID: " + productId);
        }

        return movementRepository.findByProductIdOrderByCreatedAtDescIdDesc(productId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public ProductStockMovementResponse registrarMovimentacao(Product product,
                                                              StockMovementType type,
                                                              int quantity,
                                                              String reason,
                                                              String employeeEmail) {
        ProductStockMovement movement = new ProductStockMovement();
        movement.setProduct(product);
        movement.setType(type);
        movement.setQuantity(quantity);
        movement.setStockAfter(product.getStock());
        movement.setReason(blankToNull(reason));
        movement.setEmployeeEmail(employeeEmail);
        return toResponse(movementRepository.save(movement));
    }

    private ProductStockMovementResponse toResponse(ProductStockMovement movement) {
        return new ProductStockMovementResponse(
                movement.getId(),
                movement.getProduct().getId(),
                movement.getType(),
                movement.getQuantity(),
                movement.getStockAfter(),
                movement.getReason(),
                movement.getEmployeeEmail(),
                movement.getCreatedAt()
        );
    }

    private String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
