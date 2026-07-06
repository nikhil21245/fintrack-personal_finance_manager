package com.fintrack.alert_service.service;

import com.fintrack.alert_service.dto.response.SpendingAnomalyResponse;
import com.fintrack.alert_service.entity.Alert;
import com.fintrack.alert_service.entity.SpendingAnomaly;
import com.fintrack.alert_service.kafka.event.TransactionCreatedEvent;
import com.fintrack.alert_service.repository.AlertRepository;
import com.fintrack.alert_service.repository.SpendingAnomalyRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class AnomalyDetectionService {

    private final SpendingAnomalyRepository anomalyRepository;
    private final AlertRepository alertRepository;
    private final NotificationService notificationService;

    // Simple threshold-based anomaly detection
    // In a real system this could use statistical models
    private static final BigDecimal ANOMALY_THRESHOLD = new BigDecimal("10000");

    public void detect(TransactionCreatedEvent event) {

        if (!"EXPENSE".equals(event.getType())) return;

        if (event.getAmount().compareTo(ANOMALY_THRESHOLD) > 0) {

            String reason = String.format(
                    "Unusually high expense of ₹%.2f detected", event.getAmount());

            SpendingAnomaly anomaly = SpendingAnomaly.builder()
                    .userId(event.getUserId())
                    .transactionId(event.getTransactionId())
                    .reason(reason)
                    .severity(Alert.Severity.HIGH)
                    .build();

            anomalyRepository.save(anomaly);

            // Also create an alert for this anomaly
            Alert alert = Alert.builder()
                    .userId(event.getUserId())
                    .message(reason)
                    .severity(Alert.Severity.HIGH)
                    .read(false)
                    .build();

            alert = alertRepository.save(alert);
            notificationService.notify(alert);

            log.info("Spending anomaly detected for userId: {} amount: {}",
                    event.getUserId(), event.getAmount());
        }
    }

    public List<SpendingAnomalyResponse> getAnomalies(Long userId) {
        return anomalyRepository
                .findByUserIdOrderByDetectedAtDesc(userId)
                .stream()
                .map(a -> SpendingAnomalyResponse.builder()
                        .id(a.getId())
                        .userId(a.getUserId())
                        .transactionId(a.getTransactionId())
                        .reason(a.getReason())
                        .severity(a.getSeverity().name())
                        .detectedAt(a.getDetectedAt())
                        .build())
                .collect(Collectors.toList());
    }
}