package com.fintrack.alert_service.controller;

import com.fintrack.alert_service.dto.request.AlertRuleRequest;
import com.fintrack.alert_service.dto.response.AlertRuleResponse;
import com.fintrack.alert_service.service.AlertRuleService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/alert-rules")
@RequiredArgsConstructor
public class AlertRuleController {

    private final AlertRuleService alertRuleService;

    @PostMapping
    public ResponseEntity<AlertRuleResponse> create(
            @RequestHeader("X-User-Id") Long userId,
            @Valid @RequestBody AlertRuleRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(alertRuleService.create(userId, request));
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<AlertRuleResponse>> getByUser(
            @PathVariable Long userId) {
        return ResponseEntity.ok(alertRuleService.getByUser(userId));
    }

    @PutMapping("/{id}")
    public ResponseEntity<AlertRuleResponse> update(
            @PathVariable Long id,
            @Valid @RequestBody AlertRuleRequest request) {
        return ResponseEntity.ok(alertRuleService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> delete(@PathVariable Long id) {
        alertRuleService.delete(id);
        return ResponseEntity.ok("Alert rule deleted");
    }

    @PutMapping("/{id}/toggle")
    public ResponseEntity<AlertRuleResponse> toggle(@PathVariable Long id) {
        return ResponseEntity.ok(alertRuleService.toggle(id));
    }
}
