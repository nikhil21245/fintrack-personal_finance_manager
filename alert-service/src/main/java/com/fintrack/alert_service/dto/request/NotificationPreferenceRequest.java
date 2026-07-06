package com.fintrack.alert_service.dto.request;

import com.fintrack.alert_service.entity.NotificationPreference;
import lombok.Data;

@Data
public class NotificationPreferenceRequest {
    private boolean emailEnabled;
    private boolean smsEnabled;
    private boolean pushEnabled;
    private NotificationPreference.NotificationFrequency frequency;
}
