package com.fintrack.budget_service.dto.response;

import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SavingsGoalProgressResponse {
    private Long goalId;
    private String goalName;
    private BigDecimal targetAmount;
    private BigDecimal savedAmount;
    private BigDecimal remainingAmount;
    private Double progressPercentage;    // savedAmount / targetAmount * 100
    private boolean goalMet;
}