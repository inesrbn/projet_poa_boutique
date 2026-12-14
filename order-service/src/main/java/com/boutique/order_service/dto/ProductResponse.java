package com.boutique.order_service.dto;

import java.math.BigDecimal;

public record ProductResponse(Long id, String nom, String description, BigDecimal prix,
                              Integer stock, String imageUrl) {
}
