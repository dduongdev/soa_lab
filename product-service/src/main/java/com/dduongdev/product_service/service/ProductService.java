package com.dduongdev.product_service.service;

import java.util.List;
import java.util.Optional;

import com.dduongdev.product_service.dto.CreateProductRequestDTO;
import com.dduongdev.product_service.dto.UpdateProductRequestDTO;
import com.dduongdev.product_service.entity.Product;

public interface ProductService {
    List<Product> getAll();
    Optional<Product> getById(Long id);
    Product create(CreateProductRequestDTO productDTO); 
    Optional<Product> update(Long id, UpdateProductRequestDTO productDTO);
    boolean delete(Long id);
    void reduceStock(Long id, Integer quantityToReduce);
    void increaseStock(Long id, Integer quantityToIncrease);
}