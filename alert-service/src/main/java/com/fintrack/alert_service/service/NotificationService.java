package com.fintrack.alert_service.service;

import com.fintrack.alert_service.dto.request.NotificationPreferenceRequest;
import com.fintrack.alert_service.dto.response.NotificationLogResponse;
import com.fintrack.alert_service.dto.response.NotificationPreferenceResponse;
import com.fintrack.alert_service.entity.Alert;
import com.fintrack.alert_service.entity.NotificationLog;
import com.fintrack.alert_service.entity.NotificationPreference;
import com.fintrack.alert_service.repository.NotificationLogRepository;
import com.fintrack.alert_service.repository.NotificationPreferenceRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationService {

    private final NotificationPreferenceRepository preferenceRepository;
    private final NotificationLogRepository notificationLogRepository;

    public void notify(Alert alert) {
        NotificationPreference pref = preferenceRepository
                .findByUserId(alert.getUserId())
                .orElse(defaultPreference(alert.getUserId()));

        if (pref.isEmailEnabled()) {
            sendAndLog(alert, NotificationLog.NotificationChannel.EMAIL);
        }
        if (pref.isSmsEnabled()) {
            sendAndLog(alert, NotificationLog.NotificationChannel.SMS);
        }
        if (pref.isPushEnabled()) {
            sendAndLog(alert, NotificationLog.NotificationChannel.PUSH);
        }
    }

    private void sendAndLog(Alert alert, NotificationLog.NotificationChannel channel) {

        log.info("Sending {} notification to userId: {} message: {}",
                channel, alert.getUserId(), alert.getMessage());

        NotificationLog log = NotificationLog.builder()
                .alertId(alert.getId())
                .userId(alert.getUserId())
                .channel(channel)
                .status(NotificationLog.NotificationStatus.SENT)
                .build();
        notificationLogRepository.save(log);
    }

    public NotificationPreferenceResponse getPreference(Long userId) {
        NotificationPreference pref = preferenceRepository
                .findByUserId(userId)
                .orElse(defaultPreference(userId));
        return toResponse(pref);
    }

    public NotificationPreferenceResponse updatePreference(
            Long userId, NotificationPreferenceRequest request) {

        NotificationPreference pref = preferenceRepository
                .findByUserId(userId)
                .orElse(NotificationPreference.builder().userId(userId).build());

        pref.setEmailEnabled(request.isEmailEnabled());
        pref.setSmsEnabled(request.isSmsEnabled());
        pref.setPushEnabled(request.isPushEnabled());
        pref.setFrequency(request.getFrequency());

        return toResponse(preferenceRepository.save(pref));
    }

    public List<NotificationLogResponse> getLogs(Long userId) {
        return notificationLogRepository
                .findByUserIdOrderBySentAtDesc(userId)
                .stream().map(this::toLogResponse)
                .collect(Collectors.toList());
    }

    private NotificationPreference defaultPreference(Long userId) {
        return NotificationPreference.builder()
                .userId(userId)
                .emailEnabled(true)
                .smsEnabled(false)
                .pushEnabled(true)
                .frequency(NotificationPreference.NotificationFrequency.INSTANT)
                .build();
    }

    private NotificationPreferenceResponse toResponse(NotificationPreference p) {
        return NotificationPreferenceResponse.builder()
                .userId(p.getUserId())
                .emailEnabled(p.isEmailEnabled())
                .smsEnabled(p.isSmsEnabled())
                .pushEnabled(p.isPushEnabled())
                .frequency(p.getFrequency() != null ? p.getFrequency().name() : "INSTANT")
                .build();
    }

    private NotificationLogResponse toLogResponse(NotificationLog l) {
        return NotificationLogResponse.builder()
                .id(l.getId())
                .alertId(l.getAlertId())
                .userId(l.getUserId())
                .channel(l.getChannel().name())
                .status(l.getStatus().name())
                .sentAt(l.getSentAt())
                .build();
    }
}