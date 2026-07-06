package com.fintrack.report_service.kafka.event;

import lombok.*;

// ReportGeneratedEvent.java
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReportGeneratedEvent {
    private Long reportId;
    private Long userId;
    private Integer month;
    private Integer year;
    private String status;
}