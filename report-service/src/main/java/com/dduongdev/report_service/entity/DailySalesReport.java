package com.dduongdev.report_service.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "daily_sales_reports")
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class DailySalesReport {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private LocalDate reportDate;

    private BigDecimal totalRevenue; 
    private BigDecimal totalCost;   
    private BigDecimal totalProfit;  
    private Integer totalOrders;    
    private Integer totalProductsSold; 
}