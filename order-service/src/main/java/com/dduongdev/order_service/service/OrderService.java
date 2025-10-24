package com.dduongdev.order_service.service;

import java.util.List;

import com.dduongdev.order_service.dto.OrderResponseDTO;

public interface OrderService {
    List<OrderResponseDTO> getAll();
}
