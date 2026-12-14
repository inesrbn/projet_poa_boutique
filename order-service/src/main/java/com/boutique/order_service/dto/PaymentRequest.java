package com.boutique.order_service.dto;

import java.math.BigDecimal;

public record PaymentRequest(Long orderId, BigDecimal montant, String moyen) {
}
