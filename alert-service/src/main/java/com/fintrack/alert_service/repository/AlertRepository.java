package com.fintrack.alert_service.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.fintrack.alert_service.entity.Alert;

import java.util.List;

public interface AlertRepository extends JpaRepository<Alert, Long> {
    List<Alert> findByUserIdOrderByTriggeredAtDesc(Long userId);
    List<Alert> findByUserIdAndRead(Long userId, boolean read);
    long countByUserIdAndRead(Long userId, boolean read);
}