package com.boutique.product_service.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public record CreateProductRequest(
        @NotBlank String nom,
        String description,
        @NotNull @DecimalMin(value = "0.0", inclusive = true) BigDecimal prix,
        @NotNull @Min(0) Integer stock,
        String imageUrl
) {
}