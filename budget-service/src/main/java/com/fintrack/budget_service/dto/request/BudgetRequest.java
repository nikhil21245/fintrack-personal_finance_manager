package com.fintrack.budget_service.dto.request;

import com.fintrack.budget_service.entity.Budget;
import jakarta.validation.constraints.*;
import lombok.Data;

import java.math.BigDecimal;

// BudgetRequest.java
@Data
public class BudgetRequest {

    @NotBlank(message = "Budget name is required")
    private String name;

    @NotNull(message = "Total limit is required")
    @DecimalMin(value = "1.00", message = "Limit must be greater than 0")
    private BigDecimal totalLimit;

    @NotNull(message = "Month is required")
    @Min(1) @Max(12)
    private Integer month;

    @NotNull(message = "Year is required")
    private Integer year;

    private Budget.BudgetStatus status = Budget.BudgetStatus.ACTIVE;
}

// BudgetCategoryRequest.java

// SavingsGoalRequest.java


// ContributionRequest.java
