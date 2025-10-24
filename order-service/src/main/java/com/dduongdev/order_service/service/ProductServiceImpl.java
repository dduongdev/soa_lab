package com.dduongdev.order_service.service;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.dduongdev.order_service.dto.ProductResponseDTO;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Service
public class ProductServiceImpl implements ProductService {

    private final RestTemplate restTemplate;

    @Value("${product.service.url}")
    private String productServiceUrl;

    @Override
    public Optional<ProductResponseDTO> getProductById(Long id) {
        String url = productServiceUrl + "/" + id;
        ProductResponseDTO product = restTemplate.getForObject(url, ProductResponseDTO.class);
        return Optional.ofNullable(product);
    }

    @Override
    public List<ProductResponseDTO> getProductsByIds(List<Long> ids) {
        String url = productServiceUrl + "/batch?ids=" + String.join(",", ids.stream().map(String::valueOf).toArray(String[]::new));
        ProductResponseDTO[] products = restTemplate.getForObject(url, ProductResponseDTO[].class);
        return List.of(products);
    }
    
}
