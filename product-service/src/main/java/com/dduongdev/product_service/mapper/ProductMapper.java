package com.dduongdev.product_service.mapper;

import com.dduongdev.product_service.dto.CreateProductRequestDTO;
import com.dduongdev.product_service.dto.ProductResponseDTO;
import com.dduongdev.product_service.dto.UpdateProductRequestDTO;
import com.dduongdev.product_service.entity.Product;
import org.springframework.stereotype.Component;

@Component // Để có thể inject vào controller nếu cần, hoặc dùng static
public class ProductMapper {

    public static ProductResponseDTO toProductResponseDTO(Product product) {
        return new ProductResponseDTO(
            product.getId(),
            product.getName(),
            product.getDescription(),
            product.getPrice(),
            product.getQuantity(),
            product.getCreatedAt(),
            product.getUpdatedAt()
        );
    }

    public static Product toProductEntity(CreateProductRequestDTO dto) {
        Product product = new Product();
        product.setName(dto.name());
        product.setDescription(dto.description());
        product.setPrice(dto.price());
        product.setQuantity(dto.quantity());
        return product;
    }

    // Phương thức này cập nhật một entity đã có từ DTO
    public static void updateProductFromDTO(Product product, UpdateProductRequestDTO dto) {
        product.setName(dto.name());
        product.setDescription(dto.description());
        product.setPrice(dto.price());
        product.setQuantity(dto.quantity());
    }
}