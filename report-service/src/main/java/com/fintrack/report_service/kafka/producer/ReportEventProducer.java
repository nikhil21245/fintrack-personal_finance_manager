package com.fintrack.report_service.kafka.producer;

import com.fintrack.report_service.kafka.event.ReportGeneratedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

// ReportEventProducer.java
@Component
@RequiredArgsConstructor
@Slf4j
public class ReportEventProducer {

    private final KafkaTemplate<String, ReportGeneratedEvent> kafkaTemplate;

    @Value("${kafka.topics.report-generated}")
    private String reportGeneratedTopic;

    public void publishReportGenerated(ReportGeneratedEvent event) {
        kafkaTemplate.send(reportGeneratedTopic,
                String.valueOf(event.getUserId()), event);
        log.info("Published report.generated for userId: {} reportId: {}",
                event.getUserId(), event.getReportId());
    }
}