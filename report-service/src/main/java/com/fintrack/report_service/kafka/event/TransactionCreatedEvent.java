package com.fintrack.report_service.kafka.event;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

// TransactionCreatedEvent.java
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class TransactionCreatedEvent {
    private Long transactionId;
    private Long userId;
    private java.math.BigDecimal amount;
    private String type;
    private String description;
    private java.time.LocalDate date;
    private Long categoryId;
}

