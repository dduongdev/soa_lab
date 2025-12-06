package com.dduongdev.report_service.service;

import com.dduongdev.report_service.client.OrderClient;
import com.dduongdev.report_service.client.ProductClient;
import com.dduongdev.report_service.dto.*;
import com.dduongdev.report_service.entity.DailySalesReport;
import com.dduongdev.report_service.entity.ProductPerformanceReport;
import com.dduongdev.report_service.repository.DailySalesReportRepository;
import com.dduongdev.report_service.repository.ProductPerformanceReportRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ReportService {

    private final OrderClient orderClient;
    private final ProductClient productClient;
    private final DailySalesReportRepository dailyRepo;
    private final ProductPerformanceReportRepository productRepo;

    @Transactional
    public void generateDailyReport() {
        LocalDate today = LocalDate.now();

        List<OrderResponseDTO> orders = orderClient.getAllOrders();
        List<ProductResponseDTO> products = productClient.getAllProducts();

        Map<Long, ProductResponseDTO> productMap = products.stream()
                .collect(Collectors.toMap(ProductResponseDTO::getId, Function.identity()));

        List<OrderResponseDTO> todayOrders = orders.stream()
                .filter(o -> "COMPLETED".equalsIgnoreCase(o.getStatus()))
                .collect(Collectors.toList());

        BigDecimal totalRevenue = BigDecimal.ZERO;
        BigDecimal totalCost = BigDecimal.ZERO;
        int totalItemsSold = 0;

        for (OrderResponseDTO order : todayOrders) {
            BigDecimal orderAmount = order.getTotalAmount() != null ? order.getTotalAmount() : BigDecimal.ZERO;
            totalRevenue = totalRevenue.add(orderAmount);

            if (order.getOrderItems() != null) {
                for (OrderItemResponseDTO item : order.getOrderItems()) {
                    totalItemsSold += item.getQuantity();

                    ProductResponseDTO product = productMap.get(item.getProductId());
                    
                    if (product != null) {
                        BigDecimal assumedCostPrice = product.getPrice() != null ? product.getPrice() : BigDecimal.ZERO;
                        
                        BigDecimal itemCost = assumedCostPrice.multiply(BigDecimal.valueOf(item.getQuantity()));
                        
                        totalCost = totalCost.add(itemCost);
                    }
                }
            }
        }

        BigDecimal totalProfit = totalRevenue.subtract(totalCost);

        DailySalesReport dailyReport = DailySalesReport.builder()
                .reportDate(today)
                .totalOrders(todayOrders.size())
                .totalRevenue(totalRevenue)
                .totalCost(totalCost)
                .totalProfit(totalProfit)
                .totalProductsSold(totalItemsSold)
                .build();

        dailyRepo.findByReportDate(today).ifPresent(dailyRepo::delete);
        dailyRepo.save(dailyReport);

        Map<Long, Integer> productSalesMap = todayOrders.stream()
                .flatMap(o -> o.getOrderItems().stream())
                .collect(Collectors.groupingBy(
                        OrderItemResponseDTO::getProductId,
                        Collectors.summingInt(OrderItemResponseDTO::getQuantity)
                ));

        productRepo.deleteByReportDate(today);

        for (ProductResponseDTO product : products) {
            Integer soldQty = productSalesMap.getOrDefault(product.getId(), 0);

            BigDecimal currentPrice = product.getPrice() != null ? product.getPrice() : BigDecimal.ZERO;
            

            BigDecimal revenue = currentPrice.multiply(BigDecimal.valueOf(soldQty));

            ProductPerformanceReport productReport = ProductPerformanceReport.builder()
                    .productId(product.getId())
                    .productName(product.getName())
                    .quantitySold(soldQty)
                    .stockRemaining(product.getStockQuantity())
                    .revenueGenerated(revenue)
                    .reportDate(today)
                    .build();

            productRepo.save(productReport);
        }
    }

    public List<DailySalesReport> getAllDailyReports() {
        return dailyRepo.findAll();
    }

    public List<ProductPerformanceReport> getProductReportsByDate(LocalDate date) {
        return productRepo.findByReportDate(date);
    }

    /**
     * Tạo báo cáo riêng cho đơn hàng (orders report)
     */
    @Transactional
    public DailySalesReport generateOrdersReport() {
        LocalDate today = LocalDate.now();

        List<OrderResponseDTO> orders = orderClient.getAllOrders();
        List<ProductResponseDTO> products = productClient.getAllProducts();

        Map<Long, ProductResponseDTO> productMap = products.stream()
                .collect(Collectors.toMap(ProductResponseDTO::getId, Function.identity()));

        List<OrderResponseDTO> todayOrders = orders.stream()
                .filter(o -> "COMPLETED".equalsIgnoreCase(o.getStatus()))
                .collect(Collectors.toList());

        BigDecimal totalRevenue = BigDecimal.ZERO;
        BigDecimal totalCost = BigDecimal.ZERO;
        int totalItemsSold = 0;

        for (OrderResponseDTO order : todayOrders) {
            BigDecimal orderAmount = order.getTotalAmount() != null ? order.getTotalAmount() : BigDecimal.ZERO;
            totalRevenue = totalRevenue.add(orderAmount);

            if (order.getOrderItems() != null) {
                for (OrderItemResponseDTO item : order.getOrderItems()) {
                    totalItemsSold += item.getQuantity();

                    ProductResponseDTO product = productMap.get(item.getProductId());
                    
                    if (product != null) {
                        BigDecimal assumedCostPrice = product.getPrice() != null ? product.getPrice() : BigDecimal.ZERO;
                        BigDecimal itemCost = assumedCostPrice.multiply(BigDecimal.valueOf(item.getQuantity()));
                        totalCost = totalCost.add(itemCost);
                    }
                }
            }
        }

        BigDecimal totalProfit = totalRevenue.subtract(totalCost);

        DailySalesReport dailyReport = DailySalesReport.builder()
                .reportDate(today)
                .totalOrders(todayOrders.size())
                .totalRevenue(totalRevenue)
                .totalCost(totalCost)
                .totalProfit(totalProfit)
                .totalProductsSold(totalItemsSold)
                .build();

        dailyRepo.findByReportDate(today).ifPresent(dailyRepo::delete);
        return dailyRepo.save(dailyReport);
    }

    /**
     * Tạo báo cáo riêng cho sản phẩm (products report)
     */
    @Transactional
    public List<ProductPerformanceReport> generateProductsReport() {
        LocalDate today = LocalDate.now();

        List<OrderResponseDTO> orders = orderClient.getAllOrders();
        List<ProductResponseDTO> products = productClient.getAllProducts();

        List<OrderResponseDTO> todayOrders = orders.stream()
                .filter(o -> "COMPLETED".equalsIgnoreCase(o.getStatus()))
                .collect(Collectors.toList());

        Map<Long, Integer> productSalesMap = todayOrders.stream()
                .flatMap(o -> o.getOrderItems().stream())
                .collect(Collectors.groupingBy(
                        OrderItemResponseDTO::getProductId,
                        Collectors.summingInt(OrderItemResponseDTO::getQuantity)
                ));

        productRepo.deleteByReportDate(today);

        List<ProductPerformanceReport> reports = new java.util.ArrayList<>();
        for (ProductResponseDTO product : products) {
            Integer soldQty = productSalesMap.getOrDefault(product.getId(), 0);
            BigDecimal currentPrice = product.getPrice() != null ? product.getPrice() : BigDecimal.ZERO;
            BigDecimal revenue = currentPrice.multiply(BigDecimal.valueOf(soldQty));

            ProductPerformanceReport productReport = ProductPerformanceReport.builder()
                    .productId(product.getId())
                    .productName(product.getName())
                    .quantitySold(soldQty)
                    .stockRemaining(product.getStockQuantity())
                    .revenueGenerated(revenue)
                    .reportDate(today)
                    .build();

            reports.add(productRepo.save(productReport));
        }

        return reports;
    }

    /**
     * Lấy một báo cáo đơn hàng theo ID
     */
    public DailySalesReport getOrderReportById(Long id) {
        return dailyRepo.findById(id).orElse(null);
    }

    /**
     * Lấy một báo cáo sản phẩm theo ID
     */
    public ProductPerformanceReport getProductReportById(Long id) {
        return productRepo.findById(id).orElse(null);
    }
}