package com.fintrack.transactionservice.kafka.event;


import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;


@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class TransactionCreatedEvent {

    private Long transactionId;
    private Long userId;
    private BigDecimal amount;
    private String type;
    private String description;
    private LocalDate date;
    private Long categoryId;
}