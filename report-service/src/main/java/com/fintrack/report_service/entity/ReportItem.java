package com.fintrack.report_service.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "report_items")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReportItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "report_id", nullable = false)
    private Long reportId;

    @Column(name = "category_id")
    private Long categoryId;

    @Column(name = "category_name")
    private String categoryName;

    @Column(name = "total_spent", precision = 12, scale = 2)
    private java.math.BigDecimal totalSpent;

    @Column(name = "total_income", precision = 12, scale = 2)
    private java.math.BigDecimal totalIncome;

    @Column(name = "transaction_count")
    private Integer transactionCount;
}