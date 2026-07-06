package com.fintrack.report_service.service;

import com.fintrack.report_service.batch.ReportJobConfig;
import com.fintrack.report_service.dto.response.*;
import com.fintrack.report_service.entity.MonthlySnapshot;
import com.fintrack.report_service.entity.Report;
import com.fintrack.report_service.repository.ExportLogRepository;
import com.fintrack.report_service.repository.MonthlySnapshotRepository;
import com.fintrack.report_service.repository.ReportItemRepository;
import com.fintrack.report_service.repository.ReportRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ReportService {

    private final ReportRepository reportRepository;
    private final ReportItemRepository reportItemRepository;
    private final MonthlySnapshotRepository snapshotRepository;
    private final ExportLogRepository exportLogRepository;
    private final PdfExportService pdfExportService;
    private final ReportJobConfig reportJobConfig;

    public ReportResponse generateManual(Long userId) {
        reportJobConfig.generateReportForUser(userId);
        Report report = reportRepository
                .findTopByUserIdOrderByCreatedAtDesc(userId)
                .orElseThrow(() -> new RuntimeException("Report not found"));
        return toResponse(report);
    }

    public ReportResponse getById(Long id) {
        return toResponse(reportRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Report not found")));
    }

    public List<ReportResponse> getByUser(Long userId) {
        return reportRepository.findByUserIdOrderByCreatedAtDesc(userId)
                .stream().map(this::toResponse)
                .collect(Collectors.toList());
    }

    public ReportResponse getLatest(Long userId) {
        return toResponse(reportRepository
                .findTopByUserIdOrderByCreatedAtDesc(userId)
                .orElseThrow(() -> new RuntimeException("No reports found")));
    }

    public void delete(Long id) {
        reportRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Report not found"));
        reportRepository.deleteById(id);
    }

    public List<ReportItemResponse> getReportItems(Long reportId) {
        return reportItemRepository.findByReportId(reportId)
                .stream()
                .map(i -> ReportItemResponse.builder()
                        .id(i.getId())
                        .categoryName(i.getCategoryName())
                        .totalSpent(i.getTotalSpent())
                        .totalIncome(i.getTotalIncome())
                        .transactionCount(i.getTransactionCount())
                        .build())
                .collect(Collectors.toList());
    }

    public byte[] exportPdf(Long reportId, Long userId) {
        return pdfExportService.exportReportAsPdf(reportId, userId);
    }

    public List<ExportLogResponse> getExportLogs(Long userId) {
        return exportLogRepository.findByUserIdOrderByExportedAtDesc(userId)
                .stream()
                .map(l -> ExportLogResponse.builder()
                        .id(l.getId())
                        .reportId(l.getReportId())
                        .userId(l.getUserId())
                        .exportFormat(l.getExportFormat().name())
                        .exportedAt(l.getExportedAt())
                        .build())
                .collect(Collectors.toList());
    }

    public List<MonthlySnapshotResponse> getAllSnapshots(Long userId) {
        return snapshotRepository.findByUserIdOrderByYearDescMonthDesc(userId)
                .stream()
                .map(s -> MonthlySnapshotResponse.builder()
                        .id(s.getId())
                        .userId(s.getUserId())
                        .month(s.getMonth())
                        .year(s.getYear())
                        .totalIncome(s.getTotalIncome())
                        .totalExpense(s.getTotalExpense())
                        .netSavings(s.getNetSavings())
                        .build())
                .collect(Collectors.toList());
    }

    public MonthlySnapshotResponse getSnapshot(Long userId,
                                               Integer month, Integer year) {
        MonthlySnapshot s = snapshotRepository
                .findByUserIdAndMonthAndYear(userId, month, year)
                .orElseThrow(() -> new RuntimeException("Snapshot not found"));
        return MonthlySnapshotResponse.builder()
                .id(s.getId())
                .userId(s.getUserId())
                .month(s.getMonth())
                .year(s.getYear())
                .totalIncome(s.getTotalIncome())
                .totalExpense(s.getTotalExpense())
                .netSavings(s.getNetSavings())
                .build();
    }

    public List<TrendResponse> getTrend(Long userId) {
        return snapshotRepository
                .findByUserIdOrderByYearDescMonthDesc(userId)
                .stream().limit(6)   // last 6 months
                .map(s -> TrendResponse.builder()
                        .month(s.getMonth())
                        .year(s.getYear())
                        .totalIncome(s.getTotalIncome())
                        .totalExpense(s.getTotalExpense())
                        .netSavings(s.getNetSavings())
                        .build())
                .collect(Collectors.toList());
    }

    public TrendResponse getTopCategories(Long userId) {
        // Simplified — returns latest month snapshot
        // In production: aggregate ReportItems by category across months
        MonthlySnapshot s = snapshotRepository
                .findByUserIdOrderByYearDescMonthDesc(userId)
                .stream().findFirst()
                .orElseThrow(() -> new RuntimeException("No data found"));
        return TrendResponse.builder()
                .month(s.getMonth())
                .year(s.getYear())
                .totalIncome(s.getTotalIncome())
                .totalExpense(s.getTotalExpense())
                .netSavings(s.getNetSavings())
                .build();
    }

    private ReportResponse toResponse(Report r) {
        return ReportResponse.builder()
                .id(r.getId())
                .userId(r.getUserId())
                .reportType(r.getReportType().name())
                .month(r.getMonth())
                .year(r.getYear())
                .status(r.getStatus().name())
                .generatedAt(r.getGeneratedAt())
                .createdAt(r.getCreatedAt())
                .build();
    }
}