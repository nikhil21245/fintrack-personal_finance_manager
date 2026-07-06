package com.fintrack.budget_service.controller;

import com.fintrack.budget_service.dto.request.BudgetCategoryRequest;
import com.fintrack.budget_service.dto.request.BudgetRequest;
import com.fintrack.budget_service.dto.response.BudgetCategoryResponse;
import com.fintrack.budget_service.dto.response.BudgetResponse;
import com.fintrack.budget_service.dto.response.BudgetUtilizationResponse;
import com.fintrack.budget_service.service.BudgetService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/budgets")
@RequiredArgsConstructor
public class BudgetController {

    private final BudgetService budgetService;

    @PostMapping
    public ResponseEntity<BudgetResponse> create(
            @RequestHeader("X-User-Id") Long userId,
            @Valid @RequestBody BudgetRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(budgetService.create(userId, request));
    }

    @GetMapping("/{id}")
    public ResponseEntity<BudgetResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(budgetService.getById(id));
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<BudgetResponse>> getByUser(@PathVariable Long userId) {
        return ResponseEntity.ok(budgetService.getByUser(userId));
    }

    @PutMapping("/{id}")
    public ResponseEntity<BudgetResponse> update(
            @PathVariable Long id,
            @Valid @RequestBody BudgetRequest request) {
        return ResponseEntity.ok(budgetService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> delete(@PathVariable Long id) {
        budgetService.delete(id);
        return ResponseEntity.ok("Budget deleted");
    }

    @GetMapping("/{id}/utilization")
    public ResponseEntity<BudgetUtilizationResponse> getUtilization(
            @PathVariable Long id) {
        return ResponseEntity.ok(budgetService.getUtilization(id));
    }

    @GetMapping("/user/{userId}/active")
    public ResponseEntity<BudgetResponse> getActiveBudget(
            @PathVariable Long userId) {
        return ResponseEntity.ok(budgetService.getActiveBudget(userId));
    }

    @PostMapping("/{id}/categories")
    public ResponseEntity<BudgetCategoryResponse> allocateCategory(
            @PathVariable Long id,
            @Valid @RequestBody BudgetCategoryRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(budgetService.allocateCategory(id, request));
    }

    @GetMapping("/{id}/categories")
    public ResponseEntity<List<BudgetCategoryResponse>> getCategoryAllocations(
            @PathVariable Long id) {
        return ResponseEntity.ok(budgetService.getCategoryAllocations(id));
    }

    @PutMapping("/{id}/categories/{categoryId}")
    public ResponseEntity<BudgetCategoryResponse> updateCategoryAllocation(
            @PathVariable Long id,
            @PathVariable Long categoryId,
            @Valid @RequestBody BudgetCategoryRequest request) {
        return ResponseEntity.ok(
                budgetService.updateCategoryAllocation(id, categoryId, request));
    }
}