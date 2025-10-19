package com.dduongdev.product_service.dto;

import java.time.LocalDateTime;

public record ProductResponseDTO(
    Long id,
    String name,
    String description,
    Double price,
    Integer quantity,
    LocalDateTime createdAt,
    LocalDateTime updatedAt
) {}