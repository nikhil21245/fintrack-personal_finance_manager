package com.fintrack.budget_service.kafka.event;

import lombok.*;
import java.math.BigDecimal;

@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class BudgetExceededEvent {
    private Long budgetId;
    private Long userId;
    private String budgetName;
    private BigDecimal totalLimit;
    private BigDecimal spentAmount;
    private Integer month;
    private Integer year;
}