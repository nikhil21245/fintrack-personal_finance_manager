package com.fintrack.budget_service.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class BudgetCategoryRequest {

    @NotNull(message = "Category ID is required")
    private Long categoryId;

    @NotNull(message = "Allocated amount is required")
    @DecimalMin(value = "1.00")
    private BigDecimal allocatedAmount;
}
