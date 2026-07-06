package com.fintrack.alert_service.dto.response;

import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AlertResponse {
    private Long id;
    private Long userId;
    private String message;
    private String severity;
    private boolean read;
    private LocalDateTime triggeredAt;
}
