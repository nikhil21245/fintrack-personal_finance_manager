package com.fintrack.budget_service.kafka.producer;

import com.fintrack.budget_service.kafka.event.BudgetExceededEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class BudgetEventProducer {

    private final KafkaTemplate<String, BudgetExceededEvent> kafkaTemplate;

    @Value("${kafka.topics.budget-exceeded}")
    private String budgetExceededTopic;

    public void publishBudgetExceeded(BudgetExceededEvent event) {
        kafkaTemplate.send(budgetExceededTopic,
                String.valueOf(event.getUserId()),
                event);
        log.info("Published budget.exceeded event for userId: {} budgetId: {}",
                event.getUserId(), event.getBudgetId());
    }
}