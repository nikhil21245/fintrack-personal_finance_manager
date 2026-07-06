package com.fintrack.report_service.repository;

import com.fintrack.report_service.entity.ExportLog;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ExportLogRepository extends JpaRepository<ExportLog, Long> {
    List<ExportLog> findByUserIdOrderByExportedAtDesc(Long userId);
    List<ExportLog> findByReportId(Long reportId);
}