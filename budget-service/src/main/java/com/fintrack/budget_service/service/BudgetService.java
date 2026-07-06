package com.fintrack.budget_service.service;

import com.fintrack.budget_service.dto.request.BudgetCategoryRequest;
import com.fintrack.budget_service.dto.request.BudgetRequest;
import com.fintrack.budget_service.dto.response.BudgetCategoryResponse;
import com.fintrack.budget_service.dto.response.BudgetResponse;
import com.fintrack.budget_service.dto.response.BudgetUtilizationResponse;
import com.fintrack.budget_service.entity.Budget;
import com.fintrack.budget_service.entity.BudgetCategory;
import com.fintrack.budget_service.entity.BudgetUtilization;
import com.fintrack.budget_service.feign.TransactionServiceClient;
import com.fintrack.budget_service.kafka.event.BudgetExceededEvent;
import com.fintrack.budget_service.kafka.producer.BudgetEventProducer;
import com.fintrack.budget_service.repository.BudgetCategoryRepository;
import com.fintrack.budget_service.repository.BudgetRepository;
import com.fintrack.budget_service.repository.BudgetUtilizationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BudgetService {

    private final BudgetRepository budgetRepository;
    private final BudgetCategoryRepository budgetCategoryRepository;
    private final BudgetUtilizationRepository budgetUtilizationRepository;
    private final TransactionServiceClient transactionServiceClient;
    private final BudgetEventProducer budgetEventProducer;

    public BudgetResponse create(Long userId, BudgetRequest request) {
        Budget budget = Budget.builder()
                .userId(userId)
                .name(request.getName())
                .totalLimit(request.getTotalLimit())
                .month(request.getMonth())
                .year(request.getYear())
                .status(request.getStatus())
                .build();

        budget = budgetRepository.save(budget);

        // Initialize utilization record
        BudgetUtilization utilization = BudgetUtilization.builder()
                .budgetId(budget.getId())
                .spentAmount(BigDecimal.ZERO)
                .remainingAmount(budget.getTotalLimit())
                .lastUpdatedAt(LocalDateTime.now())
                .build();
        budgetUtilizationRepository.save(utilization);

        return toResponse(budget);
    }

    public BudgetResponse getById(Long id) {
        return toResponse(budgetRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Budget not found")));
    }

    public List<BudgetResponse> getByUser(Long userId) {
        return budgetRepository.findByUserId(userId)
                .stream().map(this::toResponse)
                .collect(Collectors.toList());
    }

    public BudgetResponse update(Long id, BudgetRequest request) {
        Budget budget = budgetRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Budget not found"));
        budget.setName(request.getName());
        budget.setTotalLimit(request.getTotalLimit());
        budget.setMonth(request.getMonth());
        budget.setYear(request.getYear());
        budget.setStatus(request.getStatus());
        return toResponse(budgetRepository.save(budget));
    }

    public void delete(Long id) {
        budgetRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Budget not found"));
        budgetRepository.deleteById(id);
    }

    public BudgetUtilizationResponse getUtilization(Long budgetId) {

        Budget budget = budgetRepository.findById(budgetId)
                .orElseThrow(() -> new RuntimeException("Budget not found"));

        // Feign call to Transaction Service — get live spending total
        TransactionServiceClient.TransactionSummaryDTO summary =
                transactionServiceClient.getTransactionSummary(budget.getUserId());

        BigDecimal spentAmount = summary.getTotalExpense();
        BigDecimal remainingAmount = budget.getTotalLimit().subtract(spentAmount);
        double utilizationPct = spentAmount
                .divide(budget.getTotalLimit(), 4, RoundingMode.HALF_UP)
                .multiply(BigDecimal.valueOf(100))
                .doubleValue();

        boolean exceeded = spentAmount.compareTo(budget.getTotalLimit()) > 0;

        // Update utilization record
        BudgetUtilization utilization = budgetUtilizationRepository
                .findByBudgetId(budgetId)
                .orElse(BudgetUtilization.builder().budgetId(budgetId).build());
        utilization.setSpentAmount(spentAmount);
        utilization.setRemainingAmount(remainingAmount);
        utilization.setLastUpdatedAt(LocalDateTime.now());
        budgetUtilizationRepository.save(utilization);

        // Publish Kafka event if budget exceeded
        if (exceeded) {
            BudgetExceededEvent event = BudgetExceededEvent.builder()
                    .budgetId(budget.getId())
                    .userId(budget.getUserId())
                    .budgetName(budget.getName())
                    .totalLimit(budget.getTotalLimit())
                    .spentAmount(spentAmount)
                    .month(budget.getMonth())
                    .year(budget.getYear())
                    .build();
            budgetEventProducer.publishBudgetExceeded(event);
        }

        return BudgetUtilizationResponse.builder()
                .budgetId(budgetId)
                .budgetName(budget.getName())
                .totalLimit(budget.getTotalLimit())
                .spentAmount(spentAmount)
                .remainingAmount(remainingAmount)
                .utilizationPercentage(utilizationPct)
                .exceeded(exceeded)
                .build();
    }

    public BudgetResponse getActiveBudget(Long userId) {
        return toResponse(
                budgetRepository.findByUserIdAndStatus(userId, Budget.BudgetStatus.ACTIVE)
                        .orElseThrow(() -> new RuntimeException("No active budget found")));
    }

    public BudgetCategoryResponse allocateCategory(Long budgetId,
                                                   BudgetCategoryRequest request) {
        budgetRepository.findById(budgetId)
                .orElseThrow(() -> new RuntimeException("Budget not found"));

        BudgetCategory bc = BudgetCategory.builder()
                .budgetId(budgetId)
                .categoryId(request.getCategoryId())
                .allocatedAmount(request.getAllocatedAmount())
                .build();

        bc = budgetCategoryRepository.save(bc);

        return BudgetCategoryResponse.builder()
                .id(bc.getId())
                .budgetId(bc.getBudgetId())
                .categoryId(bc.getCategoryId())
                .allocatedAmount(bc.getAllocatedAmount())
                .build();
    }

    public List<BudgetCategoryResponse> getCategoryAllocations(Long budgetId) {
        return budgetCategoryRepository.findByBudgetId(budgetId)
                .stream()
                .map(bc -> BudgetCategoryResponse.builder()
                        .id(bc.getId())
                        .budgetId(bc.getBudgetId())
                        .categoryId(bc.getCategoryId())
                        .allocatedAmount(bc.getAllocatedAmount())
                        .build())
                .collect(Collectors.toList());
    }

    public BudgetCategoryResponse updateCategoryAllocation(Long budgetId,
                                                           Long categoryId,
                                                           BudgetCategoryRequest request) {
        BudgetCategory bc = budgetCategoryRepository
                .findByBudgetIdAndCategoryId(budgetId, categoryId)
                .orElseThrow(() -> new RuntimeException("Budget category not found"));
        bc.setAllocatedAmount(request.getAllocatedAmount());
        bc = budgetCategoryRepository.save(bc);

        return BudgetCategoryResponse.builder()
                .id(bc.getId())
                .budgetId(bc.getBudgetId())
                .categoryId(bc.getCategoryId())
                .allocatedAmount(bc.getAllocatedAmount())
                .build();
    }

    private BudgetResponse toResponse(Budget b) {
        return BudgetResponse.builder()
                .id(b.getId())
                .userId(b.getUserId())
                .name(b.getName())
                .totalLimit(b.getTotalLimit())
                .month(b.getMonth())
                .year(b.getYear())
                .status(b.getStatus().name())
                .createdAt(b.getCreatedAt())
                .build();
    }
}