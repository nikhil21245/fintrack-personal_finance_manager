package com.fintrack.report_service.dto.response;

import lombok.*;

import java.math.BigDecimal;

// MonthlySnapshotResponse.java
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MonthlySnapshotResponse {
    private Long id;
    private Long userId;
    private Integer month;
    private Integer year;
    private BigDecimal totalIncome;
    private BigDecimal totalExpense;
    private BigDecimal netSavings;
}
