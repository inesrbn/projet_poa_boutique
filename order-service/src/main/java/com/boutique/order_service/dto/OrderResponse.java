package com.boutique.order_service.dto;

import com.boutique.order_service.model.Order;
import com.boutique.order_service.model.StatutCommande;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record OrderResponse(
        Long id,
        Long userId,
        BigDecimal total,
        StatutCommande statut,
        Long paymentId,
        LocalDateTime dateCreation,
        List<OrderItemResponse> items
) {
    public static OrderResponse fromEntity(Order order) {
        return new OrderResponse(order.getId(), order.getUserId(), order.getTotal(), order.getStatut(),
                order.getPaymentId(), order.getDateCreation(),
                order.getItems().stream().map(OrderItemResponse::fromEntity).toList());
    }
}
