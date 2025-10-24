package com.dduongdev.order_service.service;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.dduongdev.order_service.dto.OrderItemResponseDTO;
import com.dduongdev.order_service.dto.OrderResponseDTO;
import com.dduongdev.order_service.dto.ProductResponseDTO;
import com.dduongdev.order_service.dto.UserResponseDTO;
import com.dduongdev.order_service.entity.Order;
import com.dduongdev.order_service.entity.OrderItem;
import com.dduongdev.order_service.repository.OrderRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final UserService userService;
    private final ProductService productService;

    @Override
    @Transactional(readOnly = true)
    public List<OrderResponseDTO> getAll() {
        List<Order> orders = orderRepository.findAll();
        List<Long> customerIds = orders.stream().map(Order::getCustomerId).distinct().toList();
        List<Long> productIds = orders.stream().flatMap(order -> order.getOrderItems().stream())
                .map(OrderItem::getProductId).distinct().toList();

        Map<Long, UserResponseDTO> userLookuper = userService.getUsersByIds(customerIds).stream().collect(Collectors.toMap(UserResponseDTO::id, Function.identity()));
        Map<Long, ProductResponseDTO> productLookuper = productService.getProductsByIds(productIds).stream().collect(Collectors.toMap(ProductResponseDTO::id, Function.identity()));

        List<OrderResponseDTO> orderDTOs = orders.stream().map(order -> 
        {
            UserResponseDTO user = userLookuper.get(order.getCustomerId());
            List<OrderItemResponseDTO> orderItemDTOs = order.getOrderItems().stream().map(orderItem -> {
                Optional<ProductResponseDTO> productResponseDTO = Optional.of(productLookuper.get(orderItem.getProductId()));
                return new OrderItemResponseDTO(
                    orderItem.getId(), 
                    orderItem.getProductId(), 
                    productResponseDTO.isPresent() ? productResponseDTO.get().name() : "Unknown Product",
                    orderItem.getQuantity(), 
                    orderItem.getUnitPrice()
                );
            }).toList();

            double totalAmount = orderItemDTOs.stream()
                .mapToDouble(item -> item.unitPrice() * item.quantity()).sum();

            return new OrderResponseDTO(
                order.getId(),
                order.getCustomerId(),
                user != null ? user.username() : "Unknown User",
                totalAmount,
                order.getStatus(),
                order.getCreatedAt(),
                order.getUpdatedAt(),
                orderItemDTOs
            );
        }).toList();
        return orderDTOs;
    }
    
}
