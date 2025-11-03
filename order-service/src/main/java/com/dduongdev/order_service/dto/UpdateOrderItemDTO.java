package com.dduongdev.order_service.dto;

import jakarta.validation.constraints.Min;
import lombok.Data;

@Data
public class UpdateOrderItemDTO {
    @Min(value = 1, message = "Số lượng phải lớn hơn 0")
    private int quantity;
}