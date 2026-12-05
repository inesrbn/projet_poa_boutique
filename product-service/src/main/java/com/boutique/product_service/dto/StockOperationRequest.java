package com.boutique.product_service.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record StockOperationRequest(
        @NotNull @Min(1) Integer quantite
    ) {
}