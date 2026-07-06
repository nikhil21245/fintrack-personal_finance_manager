package com.fintrack.alert_service.kafka.event;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

// BudgetExceededEvent.java
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class BudgetExceededEvent {
    private Long budgetId;
    private Long userId;
    private String budgetName;
    private BigDecimal totalLimit;
    private BigDecimal spentAmount;
    private Integer month;
    private Integer year;
}