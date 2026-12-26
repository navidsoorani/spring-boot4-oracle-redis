package com.example.store.dto;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

import com.example.store.entity.Product;

public record ProductResponse(
        Long id,
        String name,
        String description,
        BigDecimal price,
        Integer quantity,
        Long version,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {
    public static ProductResponse from(Product product) {
        return new ProductResponse(
                product.getId(), product.getName(), product.getDescription(),
                product.getPrice(), product.getQuantity(), product.getVersion(),
                product.getCreatedAt(), product.getUpdatedAt());
    }
}
