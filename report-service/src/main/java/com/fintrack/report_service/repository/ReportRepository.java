package com.fintrack.report_service.repository;

import com.fintrack.report_service.entity.Report;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;


public interface ReportRepository extends JpaRepository<Report, Long> {
    List<Report> findByUserIdOrderByCreatedAtDesc(Long userId);
    Optional<Report> findTopByUserIdOrderByCreatedAtDesc(Long userId);
    Optional<Report> findByUserIdAndMonthAndYear(Long userId,
                                                 Integer month,
                                                 Integer year);
}

