package com.boutique.product_service.dto;

import com.boutique.product_service.model.Product;
import java.math.BigDecimal;

public record ProductResponse(
        Long id,
        String nom,
        String description,
        BigDecimal prix,
        Integer stock,
        String imageUrl
    ) {
    public static ProductResponse fromEntity(Product product) {
        return new ProductResponse(
                product.getId(),
                product.getNom(),
                product.getDescription(),
                product.getPrix(),
                product.getStock(),
                product.getImageUrl()
        );
    }
}