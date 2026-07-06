package com.fintrack.alert_service.controller;

import com.fintrack.alert_service.dto.request.NotificationPreferenceRequest;
import com.fintrack.alert_service.dto.response.NotificationLogResponse;
import com.fintrack.alert_service.dto.response.NotificationPreferenceResponse;
import com.fintrack.alert_service.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;

    @GetMapping("/notification-preferences/{userId}")
    public ResponseEntity<NotificationPreferenceResponse> getPreference(
            @PathVariable Long userId) {
        return ResponseEntity.ok(notificationService.getPreference(userId));
    }

    @PutMapping("/notification-preferences/{userId}")
    public ResponseEntity<NotificationPreferenceResponse> updatePreference(
            @PathVariable Long userId,
            @RequestBody NotificationPreferenceRequest request) {
        return ResponseEntity.ok(
                notificationService.updatePreference(userId, request));
    }

    @GetMapping("/notification-logs/user/{userId}")
    public ResponseEntity<List<NotificationLogResponse>> getLogs(
            @PathVariable Long userId) {
        return ResponseEntity.ok(notificationService.getLogs(userId));
    }
}