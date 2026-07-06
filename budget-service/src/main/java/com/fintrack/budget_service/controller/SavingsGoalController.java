package com.fintrack.budget_service.controller;

import com.fintrack.budget_service.dto.request.ContributionRequest;
import com.fintrack.budget_service.dto.request.SavingsGoalRequest;
import com.fintrack.budget_service.dto.response.SavingsGoalProgressResponse;
import com.fintrack.budget_service.dto.response.SavingsGoalResponse;
import com.fintrack.budget_service.service.SavingsGoalService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/savings-goals")
@RequiredArgsConstructor
public class SavingsGoalController {

    private final SavingsGoalService savingsGoalService;

    @PostMapping
    public ResponseEntity<SavingsGoalResponse> create(
            @RequestHeader("X-User-Id") Long userId,
            @Valid @RequestBody SavingsGoalRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(savingsGoalService.create(userId, request));
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<SavingsGoalResponse>> getByUser(
            @PathVariable Long userId) {
        return ResponseEntity.ok(savingsGoalService.getByUser(userId));
    }

    @PostMapping("/{id}/contribute")
    public ResponseEntity<SavingsGoalResponse> contribute(
            @PathVariable Long id,
            @Valid @RequestBody ContributionRequest request) {
        return ResponseEntity.ok(savingsGoalService.contribute(id, request));
    }

    @GetMapping("/{id}/progress")
    public ResponseEntity<SavingsGoalProgressResponse> getProgress(
            @PathVariable Long id) {
        return ResponseEntity.ok(savingsGoalService.getProgress(id));
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<SavingsGoalResponse> updateStatus(
            @PathVariable Long id,
            @RequestParam String status) {
        return ResponseEntity.ok(savingsGoalService.updateStatus(id, status));
    }
}