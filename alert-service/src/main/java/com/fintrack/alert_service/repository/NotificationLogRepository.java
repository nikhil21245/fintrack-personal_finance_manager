package com.fintrack.alert_service.repository;

import com.fintrack.alert_service.entity.NotificationLog;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface NotificationLogRepository
        extends JpaRepository<NotificationLog, Long> {
    List<NotificationLog> findByUserIdOrderBySentAtDesc(Long userId);
    List<NotificationLog> findByAlertId(Long alertId);
}