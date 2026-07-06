package com.fintrack.alert_service.repository;

import com.fintrack.alert_service.entity.AlertRule;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

// AlertRuleRepository.java
public interface AlertRuleRepository extends JpaRepository<AlertRule, Long> {
    List<AlertRule> findByUserId(Long userId);
    List<AlertRule> findByUserIdAndActive(Long userId, boolean active);
    List<AlertRule> findByUserIdAndRuleType(Long userId, AlertRule.RuleType ruleType);
}

// AlertRepository.java


// NotificationPreferenceRepository.java


// NotificationLogRepository.java


// SpendingAnomalyRepository.java
