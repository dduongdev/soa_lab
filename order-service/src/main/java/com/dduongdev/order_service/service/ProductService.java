package com.dduongdev.order_service.service;

import java.util.List;
import java.util.Optional;

import com.dduongdev.order_service.dto.ProductResponseDTO;

public interface ProductService {
    Optional<ProductResponseDTO> getProductById(Long id);
    List<ProductResponseDTO> getProductsByIds(List<Long> ids);
}
