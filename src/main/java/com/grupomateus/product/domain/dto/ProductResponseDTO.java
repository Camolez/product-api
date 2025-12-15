package com.grupomateus.product.domain.dto;


import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ProductResponseDTO(
        Long id,
        String name,
        String description,
        BigDecimal price,
        Integer stockQuantity,
        Boolean active,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {}