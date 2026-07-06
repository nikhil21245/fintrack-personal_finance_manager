package com.fintrack.budget_service.service;

import com.fintrack.budget_service.dto.request.ContributionRequest;
import com.fintrack.budget_service.dto.request.SavingsGoalRequest;
import com.fintrack.budget_service.dto.response.SavingsGoalProgressResponse;
import com.fintrack.budget_service.dto.response.SavingsGoalResponse;
import com.fintrack.budget_service.entity.SavingsContribution;
import com.fintrack.budget_service.entity.SavingsGoal;
import com.fintrack.budget_service.repository.SavingsContributionRepository;
import com.fintrack.budget_service.repository.SavingsGoalRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SavingsGoalService {

    private final SavingsGoalRepository savingsGoalRepository;
    private final SavingsContributionRepository savingsContributionRepository;

    public SavingsGoalResponse create(Long userId, SavingsGoalRequest request) {
        SavingsGoal goal = SavingsGoal.builder()
                .userId(userId)
                .goalName(request.getGoalName())
                .targetAmount(request.getTargetAmount())
                .savedAmount(BigDecimal.ZERO)
                .deadline(request.getDeadline())
                .status(SavingsGoal.GoalStatus.ACTIVE)
                .build();
        return toResponse(savingsGoalRepository.save(goal));
    }

    public List<SavingsGoalResponse> getByUser(Long userId) {
        return savingsGoalRepository.findByUserId(userId)
                .stream().map(this::toResponse)
                .collect(Collectors.toList());
    }

    public SavingsGoalResponse contribute(Long goalId, ContributionRequest request) {
        SavingsGoal goal = savingsGoalRepository.findById(goalId)
                .orElseThrow(() -> new RuntimeException("Savings goal not found"));

        // Save contribution record
        SavingsContribution contribution = SavingsContribution.builder()
                .goalId(goalId)
                .amount(request.getAmount())
                .note(request.getNote())
                .build();
        savingsContributionRepository.save(contribution);

        // Update total saved amount
        BigDecimal totalSaved = savingsContributionRepository.sumByGoalId(goalId);
        goal.setSavedAmount(totalSaved);

        // Auto-complete if target reached
        if (totalSaved.compareTo(goal.getTargetAmount()) >= 0) {
            goal.setStatus(SavingsGoal.GoalStatus.COMPLETED);
        }

        return toResponse(savingsGoalRepository.save(goal));
    }

    public SavingsGoalProgressResponse getProgress(Long goalId) {
        SavingsGoal goal = savingsGoalRepository.findById(goalId)
                .orElseThrow(() -> new RuntimeException("Savings goal not found"));

        BigDecimal saved = savingsContributionRepository.sumByGoalId(goalId);
        BigDecimal remaining = goal.getTargetAmount().subtract(saved);
        double progressPct = saved
                .divide(goal.getTargetAmount(), 4, RoundingMode.HALF_UP)
                .multiply(BigDecimal.valueOf(100))
                .doubleValue();

        return SavingsGoalProgressResponse.builder()
                .goalId(goalId)
                .goalName(goal.getGoalName())
                .targetAmount(goal.getTargetAmount())
                .savedAmount(saved)
                .remainingAmount(remaining.compareTo(BigDecimal.ZERO) < 0
                        ? BigDecimal.ZERO : remaining)
                .progressPercentage(Math.min(progressPct, 100.0))
                .goalMet(saved.compareTo(goal.getTargetAmount()) >= 0)
                .build();
    }

    public SavingsGoalResponse updateStatus(Long goalId, String status) {
        SavingsGoal goal = savingsGoalRepository.findById(goalId)
                .orElseThrow(() -> new RuntimeException("Savings goal not found"));
        goal.setStatus(SavingsGoal.GoalStatus.valueOf(status));
        return toResponse(savingsGoalRepository.save(goal));
    }

    private SavingsGoalResponse toResponse(SavingsGoal g) {
        return SavingsGoalResponse.builder()
                .id(g.getId())
                .userId(g.getUserId())
                .goalName(g.getGoalName())
                .targetAmount(g.getTargetAmount())
                .savedAmount(g.getSavedAmount())
                .deadline(g.getDeadline())
                .status(g.getStatus().name())
                .createdAt(g.getCreatedAt())
                .build();
    }
}