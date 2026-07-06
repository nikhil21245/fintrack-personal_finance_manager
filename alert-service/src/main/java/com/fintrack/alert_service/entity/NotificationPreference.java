package com.fintrack.alert_service.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "notification_preferences")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class NotificationPreference {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false, unique = true)
    private Long userId;

    @Column(name = "email_enabled")
    private boolean emailEnabled = true;

    @Column(name = "sms_enabled")
    private boolean smsEnabled = false;

    @Column(name = "push_enabled")
    private boolean pushEnabled = true;

    // INSTANT, DAILY, WEEKLY
    @Enumerated(EnumType.STRING)
    private NotificationFrequency frequency;

    public enum NotificationFrequency { INSTANT, DAILY, WEEKLY }
}