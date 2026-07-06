package com.fintrack.report_service.kafka.consumer;

import com.fintrack.report_service.kafka.event.TransactionCreatedEvent;
import com.fintrack.report_service.service.SnapshotService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

// TransactionEventConsumer.java
@Component
@RequiredArgsConstructor
@Slf4j
public class TransactionEventConsumer {

    private final SnapshotService snapshotService;

    @KafkaListener(
            topics = "${kafka.topics.transaction-created}",
            groupId = "report-service-group"
    )
    public void onTransactionCreated(TransactionCreatedEvent event) {
        log.info("Report service received transaction event for userId: {}",
                event.getUserId());
        // Update running aggregates for current month snapshot
        snapshotService.updateRunningSnapshot(event);
    }
}