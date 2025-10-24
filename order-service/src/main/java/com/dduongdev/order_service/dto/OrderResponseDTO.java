package com.dduongdev.order_service.dto;

import java.time.LocalDateTime;
import java.util.List;

import com.dduongdev.order_service.entity.OrderStatus;

public record OrderResponseDTO(
    Long id,
    Long customerId,
    String customerName,
    double totalAmount,
    OrderStatus status,
    LocalDateTime createdAt,
    LocalDateTime updatedAt,
    List<OrderItemResponseDTO> orderItems    
) {} 
