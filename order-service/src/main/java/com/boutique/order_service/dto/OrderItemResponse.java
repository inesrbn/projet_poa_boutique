package com.boutique.order_service.dto;

import com.boutique.order_service.model.OrderItem;
import java.math.BigDecimal;

public record OrderItemResponse(
        Long productId,
        String nom,
        BigDecimal prixUnitaire,
        Integer quantite,
        BigDecimal sousTotal
) {
    public static OrderItemResponse fromEntity(OrderItem item) {
        return new OrderItemResponse(item.getProductId(), item.getNomProduit(), item.getPrixUnitaire(),
                item.getQuantite(), item.getSousTotal());
    }
}
