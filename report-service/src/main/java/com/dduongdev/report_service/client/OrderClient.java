package com.dduongdev.report_service.client;

import com.dduongdev.report_service.dto.OrderResponseDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;

@FeignClient(name = "order-service")
public interface OrderClient {

    @GetMapping("/api/orders")
    List<OrderResponseDTO> getAllOrders();
    
    @GetMapping("/api/orders/{id}")
    OrderResponseDTO getOrderById(@PathVariable("id") Long id);
}