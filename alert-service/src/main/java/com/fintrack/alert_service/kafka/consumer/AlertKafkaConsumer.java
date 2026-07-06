package com.fintrack.alert_service.kafka.consumer;

import com.fintrack.alert_service.kafka.event.*;
import com.fintrack.alert_service.service.AlertService;
import com.fintrack.alert_service.service.AnomalyDetectionService;
import com.fintrack.alert_service.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class AlertKafkaConsumer {

    private final AlertService alertService;
    private final AnomalyDetectionService anomalyDetectionService;
    private final NotificationService notificationService;

    // Listens to transaction.created topic
    @KafkaListener(
            topics = "${kafka.topics.transaction-created}",
            groupId = "alert-service-group",
            containerFactory = "transactionKafkaListenerFactory"
    )
    public void onTransactionCreated(TransactionCreatedEvent event) {
        log.info("Received transaction.created for userId: {} amount: {}",
                event.getUserId(), event.getAmount());

        // Check large expense alert rule
        alertService.checkLargeExpenseRule(event);

        // Run anomaly detection
        anomalyDetectionService.detect(event);
    }

    // Listens to budget.exceeded topic
    @KafkaListener(
            topics = "${kafka.topics.budget-exceeded}",
            groupId = "alert-service-group",
            containerFactory = "budgetKafkaListenerFactory"
    )
    public void onBudgetExceeded(BudgetExceededEvent event) {
        log.info("Received budget.exceeded for userId: {} budgetId: {}",
                event.getUserId(), event.getBudgetId());

        alertService.createBudgetExceededAlert(event);
    }

    // Listens to report.generated topic
    @KafkaListener(
            topics = "${kafka.topics.report-generated}",
            groupId = "alert-service-group",
            containerFactory = "reportKafkaListenerFactory"
    )
    public void onReportGenerated(ReportGeneratedEvent event) {
        log.info("Received report.generated for userId: {} reportId: {}",
                event.getUserId(), event.getReportId());

        alertService.createReportReadyAlert(event);
    }
}