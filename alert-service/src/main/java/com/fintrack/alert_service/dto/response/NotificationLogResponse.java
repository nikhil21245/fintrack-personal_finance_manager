package com.fintrack.alert_service.dto.response;

import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NotificationLogResponse {
    private Long id;
    private Long alertId;
    private Long userId;
    private String channel;
    private String status;
    private LocalDateTime sentAt;
}