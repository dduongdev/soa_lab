package com.dduongdev.report_service.client;

import java.util.List;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;

import com.dduongdev.report_service.dto.ProductResponseDTO;

@FeignClient(name = "product-service")
public interface ProductClient {
    @GetMapping("/api/products")
    List<ProductResponseDTO> getAllProducts();
}
