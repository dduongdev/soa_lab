package com.dduongdev.order_service.dto;

import java.time.LocalDateTime;

public record ProductDTO(
    Long id,
    String name,
    String description,
    Double price,
    Integer quantity,
    LocalDateTime createdAt,
    LocalDateTime updatedAt
) {}