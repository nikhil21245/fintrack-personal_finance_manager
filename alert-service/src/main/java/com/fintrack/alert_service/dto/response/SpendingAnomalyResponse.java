package com.fintrack.alert_service.dto.response;

import lombok.*;

import java.time.LocalDateTime;

// SpendingAnomalyResponse.java
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SpendingAnomalyResponse {
    private Long id;
    private Long userId;
    private Long transactionId;
    private String reason;
    private String severity;
    private LocalDateTime detectedAt;
}