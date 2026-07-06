package com.fintrack.alert_service.repository;

import com.fintrack.alert_service.entity.SpendingAnomaly;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SpendingAnomalyRepository
        extends JpaRepository<SpendingAnomaly, Long> {
    List<SpendingAnomaly> findByUserIdOrderByDetectedAtDesc(Long userId);
}