package com.dduongdev.order_service.service;

import com.dduongdev.order_service.client.ProductServiceClient;
import com.dduongdev.order_service.dto.CreateOrderItemDTO;
import com.dduongdev.order_service.dto.ProductDTO;
import com.dduongdev.order_service.dto.UpdateOrderItemDTO;
import com.dduongdev.order_service.entity.Order;
import com.dduongdev.order_service.entity.OrderItem;
import com.dduongdev.order_service.repository.OrderItemRepository;
import com.dduongdev.order_service.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class OrderItemService {

    private final OrderItemRepository orderItemRepository;
    private final OrderRepository orderRepository;
    private final ProductServiceClient productServiceClient;

    public List<OrderItem> getOrderItemsByOrderId(Long orderId) {
        if (!orderRepository.existsById(orderId)) {
            throw new IllegalArgumentException("Không tìm thấy đơn hàng với ID: " + orderId);
        }
        return orderItemRepository.findByOrderId(orderId);
    }

    public Optional<OrderItem> getOrderItemById(Long id) {
        return orderItemRepository.findById(id);
    }

    @Transactional
    public OrderItem createOrderItem(CreateOrderItemDTO request) {
        Order order = orderRepository.findById(request.getOrderId())
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy đơn hàng với ID: " + request.getOrderId()));

        ProductDTO product = productServiceClient.getProductById(request.getProductId());
        if (product == null) throw new IllegalArgumentException("Không tìm thấy sản phẩm với ID: " + request.getProductId());
        if (product.quantity() < request.getQuantity()) throw new IllegalArgumentException("Sản phẩm '" + product.name() + "' không đủ hàng.");

        BigDecimal unitPrice = BigDecimal.valueOf(product.price());
        OrderItem newItem = new OrderItem();
        newItem.setOrder(order);
        newItem.setProductId(product.id());
        newItem.setProductName(product.name());
        newItem.setQuantity(request.getQuantity());
        newItem.setUnitPrice(unitPrice);
        newItem.setTotalPrice(unitPrice.multiply(BigDecimal.valueOf(request.getQuantity())));
        OrderItem savedItem = orderItemRepository.save(newItem);

        recalculateOrderTotalAmount(order);
        productServiceClient.reduceStock(savedItem.getProductId(), savedItem.getQuantity());
        return savedItem;
    }

    @Transactional
    public Optional<OrderItem> updateOrderItem(Long itemId, UpdateOrderItemDTO request) {
        return orderItemRepository.findById(itemId).map(item -> {
            int oldQuantity = item.getQuantity();
            int newQuantity = request.getQuantity();

            item.setQuantity(newQuantity);
            item.setTotalPrice(item.getUnitPrice().multiply(BigDecimal.valueOf(newQuantity)));
            OrderItem updatedItem = orderItemRepository.save(item);

            recalculateOrderTotalAmount(item.getOrder());

            int quantityDifference = newQuantity - oldQuantity;
            if (quantityDifference > 0) {
                productServiceClient.reduceStock(item.getProductId(), quantityDifference);
            } else if (quantityDifference < 0) {
               productServiceClient.increaseStock(item.getProductId(), -quantityDifference);
            }
            return updatedItem;
        });
    }


    @Transactional
    public boolean deleteOrderItem(Long itemId) {
        return orderItemRepository.findById(itemId).map(item -> {
            Order order = item.getOrder();
            orderItemRepository.delete(item);
            recalculateOrderTotalAmount(order);
            productServiceClient.increaseStock(item.getProductId(), item.getQuantity());
            return true;
        }).orElse(false);
    }

    private void recalculateOrderTotalAmount(Order order) {
        Order freshOrder = orderRepository.findById(order.getId()).orElseThrow();
        BigDecimal totalAmount = freshOrder.getOrderItems().stream()
                .map(OrderItem::getTotalPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        freshOrder.setTotalAmount(totalAmount);
        orderRepository.save(freshOrder);
    }
}