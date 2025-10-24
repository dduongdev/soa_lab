package com.dduongdev.order_service.dto;

public record OrderItemResponseDTO(
    Long id,
    Long productId,
    String productName,
    int quantity,
    double unitPrice
) {}
