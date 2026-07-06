package com.fintrack.alert_service.dto.response;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

// AlertRuleResponse.java
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AlertRuleResponse {
    private Long id;
    private Long userId;
    private String ruleType;
    private BigDecimal threshold;
    private boolean active;
    private LocalDateTime createdAt;
}

// AlertResponse.java



// NotificationLogResponse.java


