package com.dduongdev.order_service.client;

import com.dduongdev.order_service.dto.ProductDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Component
@FeignClient(name = "product-service") 
public interface ProductServiceClient {

    @GetMapping("/api/products/{id}") 
    ProductDTO getProductById(@PathVariable("id") Long id);

    @PostMapping("/api/products/{id}/reduce-stock")
    void reduceStock(@PathVariable("id") Long id, @RequestParam("quantityToReduce") Integer quantityToReduce);

    @PostMapping("/api/products/{id}/increase-stock")
    void increaseStock(@PathVariable("id") Long id, @RequestParam("quantityToIncrease") Integer quantityToIncrease);
}