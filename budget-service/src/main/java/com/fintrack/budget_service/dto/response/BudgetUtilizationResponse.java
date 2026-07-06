package com.fintrack.budget_service.dto.response;

import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BudgetUtilizationResponse {
    private Long budgetId;
    private String budgetName;
    private BigDecimal totalLimit;
    private BigDecimal spentAmount;
    private BigDecimal remainingAmount;
    private Double utilizationPercentage;   // spentAmount / totalLimit * 100
    private boolean exceeded;
}