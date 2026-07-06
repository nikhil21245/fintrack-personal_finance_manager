package com.fintrack.report_service.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "monthly_snapshots")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MonthlySnapshot {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(nullable = false)
    private Integer month;

    @Column(nullable = false)
    private Integer year;

    @Column(name = "total_income", precision = 12, scale = 2)
    private java.math.BigDecimal totalIncome;

    @Column(name = "total_expense", precision = 12, scale = 2)
    private java.math.BigDecimal totalExpense;

    @Column(name = "net_savings", precision = 12, scale = 2)
    private java.math.BigDecimal netSavings;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
}