package com.fintrack.budget_service.dto.response;

import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BudgetCategoryResponse {
    private Long id;
    private Long budgetId;
    private Long categoryId;
    private BigDecimal allocatedAmount;
}
