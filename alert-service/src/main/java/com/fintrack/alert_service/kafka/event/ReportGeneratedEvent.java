package com.fintrack.alert_service.kafka.event;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

// ReportGeneratedEvent.java
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ReportGeneratedEvent {
    private Long reportId;
    private Long userId;
    private Integer month;
    private Integer year;
    private String status;
}