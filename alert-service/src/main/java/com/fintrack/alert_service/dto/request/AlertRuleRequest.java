package com.fintrack.alert_service.dto.request;

import com.fintrack.alert_service.entity.AlertRule;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

// AlertRuleRequest.java
@Data
public class AlertRuleRequest {

    @NotNull(message = "Rule type is required")
    private AlertRule.RuleType ruleType;

    private BigDecimal threshold;
}


