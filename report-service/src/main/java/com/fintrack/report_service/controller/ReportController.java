package com.fintrack.report_service.controller;

import com.fintrack.report_service.dto.response.ExportLogResponse;
import com.fintrack.report_service.dto.response.MonthlySnapshotResponse;
import com.fintrack.report_service.dto.response.ReportItemResponse;
import com.fintrack.report_service.dto.response.ReportResponse;
import com.fintrack.report_service.dto.response.TrendResponse;
import com.fintrack.report_service.service.ReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/reports")
@RequiredArgsConstructor
public class ReportController {

    private final ReportService reportService;

    @PostMapping("/generate")
    public ResponseEntity<ReportResponse> generate(
            @RequestHeader("X-User-Id") Long userId) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(reportService.generateManual(userId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ReportResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(reportService.getById(id));
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<ReportResponse>> getByUser(
            @PathVariable Long userId) {
        return ResponseEntity.ok(reportService.getByUser(userId));
    }

    @GetMapping("/user/{userId}/latest")
    public ResponseEntity<ReportResponse> getLatest(@PathVariable Long userId) {
        return ResponseEntity.ok(reportService.getLatest(userId));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> delete(@PathVariable Long id) {
        reportService.delete(id);
        return ResponseEntity.ok("Report deleted");
    }

    @GetMapping("/{id}/items")
    public ResponseEntity<List<ReportItemResponse>> getItems(@PathVariable Long id) {
        return ResponseEntity.ok(reportService.getReportItems(id));
    }

    @GetMapping("/user/{userId}/snapshot/{month}/{year}")
    public ResponseEntity<MonthlySnapshotResponse> getSnapshot(
            @PathVariable Long userId,
            @PathVariable Integer month,
            @PathVariable Integer year) {
        return ResponseEntity.ok(reportService.getSnapshot(userId, month, year));
    }

    @GetMapping("/user/{userId}/snapshots")
    public ResponseEntity<List<MonthlySnapshotResponse>> getAllSnapshots(
            @PathVariable Long userId) {
        return ResponseEntity.ok(reportService.getAllSnapshots(userId));
    }

    @GetMapping("/{id}/export")
    public ResponseEntity<byte[]> exportPdf(
            @PathVariable Long id,
            @RequestHeader("X-User-Id") Long userId) {
        byte[] pdf = reportService.exportPdf(id, userId);
        return ResponseEntity.ok()
                .header("Content-Type", "application/pdf")
                .header("Content-Disposition",
                        "attachment; filename=report_" + id + ".pdf")
                .body(pdf);
    }

    @GetMapping("/export-logs/user/{userId}")
    public ResponseEntity<List<ExportLogResponse>> getExportLogs(
            @PathVariable Long userId) {
        return ResponseEntity.ok(reportService.getExportLogs(userId));
    }

    @GetMapping("/batch/status")
    public ResponseEntity<String> getBatchStatus() {
        return ResponseEntity.ok("Batch job runs on 1st of every month at midnight");
    }

    @PostMapping("/batch/trigger")
    public ResponseEntity<String> triggerBatch(
            @RequestHeader("X-User-Id") Long userId) {
        reportService.generateManual(userId);
        return ResponseEntity.ok("Batch job triggered for userId: " + userId);
    }

    @GetMapping("/user/{userId}/trend")
    public ResponseEntity<List<TrendResponse>> getTrend(
            @PathVariable Long userId) {
        return ResponseEntity.ok(reportService.getTrend(userId));
    }

    @GetMapping("/user/{userId}/top-categories")
    public ResponseEntity<TrendResponse> getTopCategories(
            @PathVariable Long userId) {
        return ResponseEntity.ok(reportService.getTopCategories(userId));
    }

    @GetMapping("/user/{userId}/net-worth-trend")
    public ResponseEntity<List<TrendResponse>> getNetWorthTrend(
            @PathVariable Long userId) {
        return ResponseEntity.ok(reportService.getTrend(userId));
    }
}