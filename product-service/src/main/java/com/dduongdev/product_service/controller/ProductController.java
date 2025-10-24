package com.dduongdev.product_service.controller;

import com.dduongdev.product_service.dto.CreateProductRequestDTO;
import com.dduongdev.product_service.dto.ProductResponseDTO;
import com.dduongdev.product_service.dto.UpdateProductRequestDTO;
import com.dduongdev.product_service.entity.Product;
import com.dduongdev.product_service.mapper.ProductMapper;
import com.dduongdev.product_service.service.ProductService;
import jakarta.validation.Valid; 
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    @GetMapping
    public ResponseEntity<List<ProductResponseDTO>> getAllProducts() {
        List<Product> products = productService.getAll();
        List<ProductResponseDTO> productDTOs = products.stream()
                .map(ProductMapper::toProductResponseDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(productDTOs);
    }

    @GetMapping(value = "/batch")
    public ResponseEntity<List<ProductResponseDTO>> getProductsByIds(@RequestParam List<Long> ids) {
        List<ProductResponseDTO> productDTOs = productService.getByIds(ids).stream()
                .map(ProductMapper::toProductResponseDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(productDTOs);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProductResponseDTO> getProductById(@PathVariable Long id) {
        return productService.getById(id)
                .map(ProductMapper::toProductResponseDTO)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<ProductResponseDTO> createProduct(@Valid @RequestBody CreateProductRequestDTO productDTO) {
        Product createdProduct = productService.create(productDTO);
        ProductResponseDTO responseDTO = ProductMapper.toProductResponseDTO(createdProduct);
        return ResponseEntity.status(HttpStatus.CREATED).body(responseDTO);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProductResponseDTO> updateProduct(@PathVariable Long id, @Valid @RequestBody UpdateProductRequestDTO productDTO) {
        return productService.update(id, productDTO)
                .map(ProductMapper::toProductResponseDTO)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProduct(@PathVariable Long id) {
        boolean isDeleted = productService.delete(id);
        if (isDeleted) {
            return ResponseEntity.noContent().build();
        } else {
            return ResponseEntity.notFound().build();
        }
    }
}