package com.dduongdev.report_service.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "product_performance_reports")
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ProductPerformanceReport {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long productId;
    private String productName;
    
    private Integer quantitySold;
    private Integer stockRemaining; 
    private BigDecimal revenueGenerated;
    
    private LocalDate reportDate; 
}