package com.dduongdev.report_service.repository;

import com.dduongdev.report_service.entity.DailySalesReport;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.util.Optional;

public interface DailySalesReportRepository extends JpaRepository<DailySalesReport, Long> {
    Optional<DailySalesReport> findByReportDate(LocalDate reportDate);
}