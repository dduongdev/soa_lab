package com.dduongdev.product_service.service;

import com.dduongdev.product_service.dto.CreateProductRequestDTO;
import com.dduongdev.product_service.dto.UpdateProductRequestDTO;
import com.dduongdev.product_service.entity.Product;
import com.dduongdev.product_service.mapper.ProductMapper;
import com.dduongdev.product_service.repository.ProductRepository;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor // Tự động tạo constructor cho các trường final (Dependency Injection)
@Slf4j // Tự động tạo một biến log của SLF4J
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository; // Dependency được inject qua constructor

    /**
     * Lấy tất cả sản phẩm.
     * @return danh sách tất cả sản phẩm.
     */
    @Override
    public List<Product> getAll() {
        log.info("Fetching all products from the database.");
        return productRepository.findAll();
    }

    /**
     * Lấy một sản phẩm theo ID.
     * @param id ID của sản phẩm cần tìm.
     * @return một Optional chứa sản phẩm nếu tìm thấy, ngược lại trả về Optional rỗng.
     */
    @Override
    public Optional<Product> getById(Long id) {
        log.info("Fetching product with id: {}", id);
        return productRepository.findById(id);
    }

    @Override
    public Product create(CreateProductRequestDTO productDTO) {
        Product product = ProductMapper.toProductEntity(productDTO);
        log.info("Creating a new product with name: {}", product.getName());
        return productRepository.save(product);
    }

    @Override
    public Optional<Product> update(Long id, UpdateProductRequestDTO productDTO) {
        log.info("Attempting to update product with id: {}", id);
        return productRepository.findById(id).map(existingProduct -> {
            ProductMapper.updateProductFromDTO(existingProduct, productDTO);
            Product updatedProduct = productRepository.save(existingProduct);
            updatedProduct.setUpdatedAt(LocalDateTime.now());
            log.info("Successfully updated product with id: {}", id);
            return updatedProduct;
        });
    }

    /**
     * Xóa một sản phẩm theo ID.
     * @param id ID của sản phẩm cần xóa.
     * @return true nếu xóa thành công, false nếu không tìm thấy sản phẩm để xóa.
     */
    @Override
    public boolean delete(Long id) {
        log.info("Attempting to delete product with id: {}", id);

        // Sử dụng existsById để kiểm tra sự tồn tại trước khi xóa (hiệu quả hơn)
        if (productRepository.existsById(id)) {
            productRepository.deleteById(id);
            log.info("Successfully deleted product with id: {}", id);
            return true;
        } else {
            log.warn("Delete failed: Product with id {} not found.", id);
            return false;
        }
    }

    @Transactional
    public void reduceStock(Long productId, Integer quantityToReduce) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy sản phẩm với ID: " + productId));

        if (product.getQuantity() < quantityToReduce) {
            throw new IllegalArgumentException("Không đủ hàng tồn kho cho sản phẩm: " + product.getName());
        }

        product.setQuantity(product.getQuantity() - quantityToReduce);
        productRepository.save(product);
    }

    @Override
    public void increaseStock(Long id, Integer quantityToIncrease) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy sản phẩm với ID: " + id));

        product.setQuantity(product.getQuantity() + quantityToIncrease);
        productRepository.save(product);
    }
}