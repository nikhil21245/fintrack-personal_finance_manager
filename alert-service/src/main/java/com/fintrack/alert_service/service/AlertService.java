package com.fintrack.alert_service.service;

import com.fintrack.alert_service.dto.response.AlertResponse;
import com.fintrack.alert_service.entity.Alert;
import com.fintrack.alert_service.entity.AlertRule;
import com.fintrack.alert_service.kafka.event.BudgetExceededEvent;
import com.fintrack.alert_service.kafka.event.ReportGeneratedEvent;
import com.fintrack.alert_service.kafka.event.TransactionCreatedEvent;
import com.fintrack.alert_service.repository.AlertRepository;
import com.fintrack.alert_service.repository.AlertRuleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AlertService {

    private final AlertRepository alertRepository;
    private final AlertRuleRepository alertRuleRepository;
    private final NotificationService notificationService;

    // Called by Kafka consumer on transaction.created
    public void checkLargeExpenseRule(TransactionCreatedEvent event) {

        if (!"EXPENSE".equals(event.getType())) return;

        List<AlertRule> rules = alertRuleRepository
                .findByUserIdAndRuleType(event.getUserId(),
                        AlertRule.RuleType.LARGE_EXPENSE);

        for (AlertRule rule : rules) {
            if (!rule.isActive()) continue;

            if (rule.getThreshold() != null &&
                    event.getAmount().compareTo(rule.getThreshold()) > 0) {

                Alert alert = Alert.builder()
                        .userId(event.getUserId())
                        .alertRuleId(rule.getId())
                        .message(String.format(
                                "Large expense detected: ₹%.2f exceeds your threshold of ₹%.2f",
                                event.getAmount(), rule.getThreshold()))
                        .severity(Alert.Severity.HIGH)
                        .read(false)
                        .build();

                alert = alertRepository.save(alert);
                notificationService.notify(alert);
            }
        }
    }

    // Called by Kafka consumer on budget.exceeded
    public void createBudgetExceededAlert(BudgetExceededEvent event) {
        Alert alert = Alert.builder()
                .userId(event.getUserId())
                .message(String.format(
                        "Budget '%s' exceeded! Spent ₹%.2f of ₹%.2f limit for %d/%d",
                        event.getBudgetName(), event.getSpentAmount(),
                        event.getTotalLimit(), event.getMonth(), event.getYear()))
                .severity(Alert.Severity.HIGH)
                .read(false)
                .build();

        alert = alertRepository.save(alert);
        notificationService.notify(alert);
    }

    // Called by Kafka consumer on report.generated
    public void createReportReadyAlert(ReportGeneratedEvent event) {
        Alert alert = Alert.builder()
                .userId(event.getUserId())
                .message(String.format(
                        "Your financial report for %d/%d is ready to view.",
                        event.getMonth(), event.getYear()))
                .severity(Alert.Severity.LOW)
                .read(false)
                .build();

        alert = alertRepository.save(alert);
        notificationService.notify(alert);
    }

    public List<AlertResponse> getByUser(Long userId) {
        return alertRepository.findByUserIdOrderByTriggeredAtDesc(userId)
                .stream().map(this::toResponse)
                .collect(Collectors.toList());
    }

    public AlertResponse getById(Long id) {
        return toResponse(alertRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Alert not found")));
    }

    public AlertResponse markRead(Long id) {
        Alert alert = alertRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Alert not found"));
        alert.setRead(true);
        return toResponse(alertRepository.save(alert));
    }

    public void markAllRead(Long userId) {
        List<Alert> alerts = alertRepository.findByUserIdAndRead(userId, false);
        alerts.forEach(a -> a.setRead(true));
        alertRepository.saveAll(alerts);
    }

    public void delete(Long id) {
        alertRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Alert not found"));
        alertRepository.deleteById(id);
    }

    public long getUnreadCount(Long userId) {
        return alertRepository.countByUserIdAndRead(userId, false);
    }

    private AlertResponse toResponse(Alert a) {
        return AlertResponse.builder()
                .id(a.getId())
                .userId(a.getUserId())
                .message(a.getMessage())
                .severity(a.getSeverity().name())
                .read(a.isRead())
                .triggeredAt(a.getTriggeredAt())
                .build();
    }
}