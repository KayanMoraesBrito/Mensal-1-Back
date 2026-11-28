package com.loja.ropa.repository;

import com.loja.ropa.model.ProductStockMovement;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProductStockMovementRepository extends JpaRepository<ProductStockMovement, Long> {
    List<ProductStockMovement> findByProductIdOrderByCreatedAtDescIdDesc(Long productId);
}
