package com.dduongdev.report_service.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderResponseDTO {
    private Long id;
    private String customerName;
    private String customerEmail;
    private BigDecimal totalAmount;

    private String status; 

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // Mapping danh sách sản phẩm trong đơn
    private List<OrderItemResponseDTO> orderItems;
}