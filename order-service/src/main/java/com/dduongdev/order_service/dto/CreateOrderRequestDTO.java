package com.dduongdev.order_service.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;
import java.util.List;

@Data
public class CreateOrderRequestDTO {
    @NotEmpty(message = "Tên khách hàng không được để trống")
    private String customerName;

    @NotEmpty(message = "Email khách hàng không được để trống")
    @Email(message = "Email không hợp lệ")
    private String customerEmail;

    @NotEmpty(message = "Đơn hàng phải có ít nhất một sản phẩm")
    @Valid // Quan trọng: Để kiểm tra các item bên trong
    private List<OrderItemRequestDTO> items;
}