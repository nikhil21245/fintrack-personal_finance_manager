package com.fintrack.alert_service.controller;

import com.fintrack.alert_service.dto.response.AlertResponse;
import com.fintrack.alert_service.dto.response.SpendingAnomalyResponse;
import com.fintrack.alert_service.service.AlertService;
import com.fintrack.alert_service.service.AnomalyDetectionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/alerts")
@RequiredArgsConstructor
public class AlertController {

    private final AlertService alertService;
    private final AnomalyDetectionService anomalyDetectionService;

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<AlertResponse>> getByUser(
            @PathVariable Long userId) {
        return ResponseEntity.ok(alertService.getByUser(userId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<AlertResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(alertService.getById(id));
    }

    @PutMapping("/{id}/mark-read")
    public ResponseEntity<AlertResponse> markRead(@PathVariable Long id) {
        return ResponseEntity.ok(alertService.markRead(id));
    }

    @PutMapping("/user/{userId}/mark-all-read")
    public ResponseEntity<String> markAllRead(@PathVariable Long userId) {
        alertService.markAllRead(userId);
        return ResponseEntity.ok("All alerts marked as read");
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> delete(@PathVariable Long id) {
        alertService.delete(id);
        return ResponseEntity.ok("Alert deleted");
    }

    @GetMapping("/user/{userId}/unread-count")
    public ResponseEntity<Map<String, Long>> getUnreadCount(
            @PathVariable Long userId) {
        return ResponseEntity.ok(
                Map.of("unreadCount", alertService.getUnreadCount(userId)));
    }

    @GetMapping("/anomalies/user/{userId}")
    public ResponseEntity<List<SpendingAnomalyResponse>> getAnomalies(
            @PathVariable Long userId) {
        return ResponseEntity.ok(anomalyDetectionService.getAnomalies(userId));
    }
}