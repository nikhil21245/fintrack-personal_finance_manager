package com.fintrack.transactionservice.kafka.producer;

import com.fintrack.transactionservice.kafka.event.TransactionCreatedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class TransactionEventProducer {

    private final KafkaTemplate<String, TransactionCreatedEvent> kafkaTemplate;

    @Value("${kafka.topics.transaction-created}")
    private String transactionCreatedTopic;

    public void publishTransactionCreated(TransactionCreatedEvent event) {
        kafkaTemplate.send(transactionCreatedTopic,
                String.valueOf(event.getUserId()),  // key = userId
                event);
        log.info("Published transaction.created event for userId: {} transactionId: {}",
                event.getUserId(), event.getTransactionId());
    }
}