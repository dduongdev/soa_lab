package com.dduongdev.report_service.repository;

import com.dduongdev.report_service.entity.ProductPerformanceReport;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.util.List;

public interface ProductPerformanceReportRepository extends JpaRepository<ProductPerformanceReport, Long> {
    List<ProductPerformanceReport> findByReportDate(LocalDate reportDate);

    void deleteByReportDate(LocalDate reportDate);
}