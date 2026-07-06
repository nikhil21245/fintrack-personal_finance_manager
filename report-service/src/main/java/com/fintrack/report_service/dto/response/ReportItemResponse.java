package com.fintrack.report_service.dto.response;

import lombok.*;

import java.math.BigDecimal;

// ReportItemResponse.java
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReportItemResponse {
    private Long id;
    private String categoryName;
    private BigDecimal totalSpent;
    private BigDecimal totalIncome;
    private Integer transactionCount;
}
