package com.fintrack.alert_service.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "alert_rules")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class AlertRule {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Enumerated(EnumType.STRING)
    @Column(name = "rule_type", nullable = false)
    private RuleType ruleType;

    // threshold amount — e.g. alert if single expense > 5000
    @Column(precision = 12, scale = 2)
    private BigDecimal threshold;

    @Column(name = "is_active")
    private boolean active = true;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    public enum RuleType {
        BUDGET_EXCEEDED,
        LARGE_EXPENSE,
        GOAL_MET,
        REPORT_READY
    }
}