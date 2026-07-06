package com.fintrack.budget_service.dto.response;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

// BudgetResponse.java
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BudgetResponse {
    private Long id;
    private Long userId;
    private String name;
    private BigDecimal totalLimit;
    private Integer month;
    private Integer year;
    private String status;
    private LocalDateTime createdAt;
}

// BudgetCategoryResponse.java

// BudgetUtilizationResponse.java


// SavingsGoalResponse.java


// SavingsGoalProgressResponse.java
