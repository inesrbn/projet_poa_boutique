package com.boutique.order_service.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PaymentResponse(
        Long id,
        Long orderId,
        BigDecimal montant,
        String moyen,
        String statut,
        LocalDateTime datePaiement,
        String message
) {
}
