package com.fintrack.alert_service.service;

import com.fintrack.alert_service.dto.request.AlertRuleRequest;
import com.fintrack.alert_service.dto.response.AlertRuleResponse;
import com.fintrack.alert_service.entity.AlertRule;
import com.fintrack.alert_service.repository.AlertRuleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AlertRuleService {

    private final AlertRuleRepository alertRuleRepository;

    public AlertRuleResponse create(Long userId, AlertRuleRequest request) {
        AlertRule rule = AlertRule.builder()
                .userId(userId)
                .ruleType(request.getRuleType())
                .threshold(request.getThreshold())
                .active(true)
                .build();
        return toResponse(alertRuleRepository.save(rule));
    }

    public List<AlertRuleResponse> getByUser(Long userId) {
        return alertRuleRepository.findByUserId(userId)
                .stream().map(this::toResponse)
                .collect(Collectors.toList());
    }

    public AlertRuleResponse update(Long id, AlertRuleRequest request) {
        AlertRule rule = alertRuleRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Alert rule not found"));
        rule.setRuleType(request.getRuleType());
        rule.setThreshold(request.getThreshold());
        return toResponse(alertRuleRepository.save(rule));
    }

    public void delete(Long id) {
        alertRuleRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Alert rule not found"));
        alertRuleRepository.deleteById(id);
    }

    public AlertRuleResponse toggle(Long id) {
        AlertRule rule = alertRuleRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Alert rule not found"));
        rule.setActive(!rule.isActive());   // flip active state
        return toResponse(alertRuleRepository.save(rule));
    }

    private AlertRuleResponse toResponse(AlertRule r) {
        return AlertRuleResponse.builder()
                .id(r.getId())
                .userId(r.getUserId())
                .ruleType(r.getRuleType().name())
                .threshold(r.getThreshold())
                .active(r.isActive())
                .createdAt(r.getCreatedAt())
                .build();
    }
}