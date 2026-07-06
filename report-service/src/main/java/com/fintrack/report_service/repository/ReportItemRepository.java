package com.fintrack.report_service.repository;

import com.fintrack.report_service.entity.ReportItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ReportItemRepository extends JpaRepository<ReportItem, Long> {
    List<ReportItem> findByReportId(Long reportId);
}