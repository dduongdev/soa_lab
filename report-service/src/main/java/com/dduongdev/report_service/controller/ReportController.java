package com.dduongdev.report_service.controller;

import com.dduongdev.report_service.entity.DailySalesReport;
import com.dduongdev.report_service.entity.ProductPerformanceReport;
import com.dduongdev.report_service.service.ReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/reports")
@RequiredArgsConstructor
public class ReportController {

    private final ReportService reportService;

    @PostMapping("/generate")
    public ResponseEntity<String> generateDailyReport() {
        try {
            reportService.generateDailyReport();
            return ResponseEntity.ok("Báo cáo ngày hôm nay đã được tạo/cập nhật thành công.");
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Lỗi khi tạo báo cáo: " + e.getMessage());
        }
    }

    @GetMapping("/daily")
    public ResponseEntity<List<DailySalesReport>> getAllDailyReports() {
        return ResponseEntity.ok(reportService.getAllDailyReports());
    }

    @GetMapping("/products")
    public ResponseEntity<List<ProductPerformanceReport>> getProductPerformanceReports(
            @RequestParam(required = false) LocalDate date) {
        
        if (date == null) {
            date = LocalDate.now();
        }
        
        List<ProductPerformanceReport> reports = reportService.getProductReportsByDate(date);
        
        if (reports.isEmpty()) {
            return ResponseEntity.noContent().build();
        }
        
        return ResponseEntity.ok(reports);
    }

    // ========== Endpoints mới theo yêu cầu bài lab ==========

    /**
     * Tạo báo cáo riêng cho đơn hàng
     * POST /api/reports/orders
     */
    @PostMapping("/orders")
    public ResponseEntity<?> generateOrdersReport() {
        try {
            DailySalesReport report = reportService.generateOrdersReport();
            return ResponseEntity.ok(report);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Lỗi khi tạo báo cáo đơn hàng: " + e.getMessage());
        }
    }

    /**
     * Tạo báo cáo riêng cho sản phẩm
     * POST /api/reports/products
     */
    @PostMapping("/products")
    public ResponseEntity<?> generateProductsReport() {
        try {
            List<ProductPerformanceReport> reports = reportService.generateProductsReport();
            return ResponseEntity.ok(reports);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Lỗi khi tạo báo cáo sản phẩm: " + e.getMessage());
        }
    }

    /**
     * Lấy chi tiết một báo cáo đơn hàng theo ID
     * GET /api/reports/orders/{id}
     */
    @GetMapping("/orders/{id}")
    public ResponseEntity<?> getOrderReportById(@PathVariable Long id) {
        DailySalesReport report = reportService.getOrderReportById(id);
        if (report == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(report);
    }

    /**
     * Lấy chi tiết một báo cáo sản phẩm theo ID
     * GET /api/reports/products/{id}
     */
    @GetMapping("/products/{id}")
    public ResponseEntity<?> getProductReportById(@PathVariable Long id) {
        ProductPerformanceReport report = reportService.getProductReportById(id);
        if (report == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(report);
    }

    /**
     * Lấy tất cả báo cáo đơn hàng
     * GET /api/reports/orders
     */
    @GetMapping("/orders")
    public ResponseEntity<List<DailySalesReport>> getAllOrderReports() {
        return ResponseEntity.ok(reportService.getAllDailyReports());
    }
}