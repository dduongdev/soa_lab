package com.dduongdev.order_service.service;

import com.dduongdev.order_service.client.ProductServiceClient;
import com.dduongdev.order_service.dto.CreateOrderRequestDTO;
import com.dduongdev.order_service.dto.ProductDTO;
import com.dduongdev.order_service.entity.Order;
import com.dduongdev.order_service.entity.OrderItem;
import com.dduongdev.order_service.entity.OrderStatus;
import com.dduongdev.order_service.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Lớp Service chứa logic nghiệp vụ chính cho việc quản lý đơn hàng.
 */
@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final ProductServiceClient productServiceClient;

    /**
     * Lấy danh sách tất cả các đơn hàng.
     * @return List<Order>
     */
    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }

    /**
     * Lấy thông tin chi tiết một đơn hàng theo ID.
     * @param id ID của đơn hàng
     * @return Optional<Order>
     */
    public Optional<Order> getOrderById(Long id) {
        return orderRepository.findById(id);
    }

    /**
     * Tạo một đơn hàng mới.
     * Quá trình này bao gồm:
     * 1. Kiểm tra thông tin và số lượng tồn kho của từng sản phẩm bằng cách gọi Product Service.
     * 2. Tạo đối tượng Order và các OrderItem liên quan.
     * 3. Lưu đơn hàng vào cơ sở dữ liệu.
     * 4. Sau khi lưu thành công, gọi lại Product Service để giảm số lượng tồn kho.
     *
     * @param request DTO chứa thông tin để tạo đơn hàng.
     * @return Order đã được tạo.
     * @throws IllegalArgumentException nếu sản phẩm không tồn tại hoặc không đủ hàng.
     */
    @Transactional
    public Order createOrder(CreateOrderRequestDTO request) {
        Order order = new Order();
        order.setCustomerName(request.getCustomerName());
        order.setCustomerEmail(request.getCustomerEmail());
        order.setStatus(OrderStatus.PENDING);

        List<OrderItem> orderItems = new ArrayList<>();
        BigDecimal totalAmount = BigDecimal.ZERO;

        for (var itemRequest : request.getItems()) {
            ProductDTO product = productServiceClient.getProductById(itemRequest.getProductId());

            if (product == null) {
                throw new IllegalArgumentException("Không tìm thấy sản phẩm với ID: " + itemRequest.getProductId());
            }
            if (product.quantity() < itemRequest.getQuantity()) {
                throw new IllegalArgumentException("Sản phẩm '" + product.name() + "' không đủ số lượng tồn kho.");
            }

            BigDecimal unitPrice = BigDecimal.valueOf(product.price());
            BigDecimal totalPrice = unitPrice.multiply(BigDecimal.valueOf(itemRequest.getQuantity()));

            OrderItem orderItem = new OrderItem();
            orderItem.setProductId(product.id());
            orderItem.setProductName(product.name());
            orderItem.setQuantity(itemRequest.getQuantity());
            orderItem.setUnitPrice(unitPrice);
            orderItem.setTotalPrice(totalPrice);
            orderItem.setOrder(order); 

            orderItems.add(orderItem);
            totalAmount = totalAmount.add(totalPrice); 
        }

        order.setOrderItems(orderItems);
        order.setTotalAmount(totalAmount);

        Order savedOrder = orderRepository.save(order);

        for (var item : savedOrder.getOrderItems()) {
            productServiceClient.reduceStock(item.getProductId(), item.getQuantity());
        }

        return savedOrder;
    }

    /**
     * Cập nhật trạng thái của một đơn hàng.
     * @param id ID của đơn hàng cần cập nhật.
     * @param status Trạng thái mới.
     * @return Optional<Order> chứa đơn hàng đã được cập nhật.
     */
    public Optional<Order> updateOrderStatus(Long id, OrderStatus status) {
        return orderRepository.findById(id).map(order -> {
            order.setStatus(status);
            return orderRepository.save(order);
        });
    }

    /**
     * Xóa một đơn hàng.
     * @param id ID của đơn hàng cần xóa.
     * @return true nếu xóa thành công, false nếu không tìm thấy đơn hàng.
     */
    public boolean deleteOrder(Long id) {
        if (orderRepository.existsById(id)) {
            orderRepository.deleteById(id);
            return true;
        }
        return false;
    }
}