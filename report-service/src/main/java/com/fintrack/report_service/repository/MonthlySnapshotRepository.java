package com.fintrack.report_service.repository;

import com.fintrack.report_service.entity.MonthlySnapshot;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface MonthlySnapshotRepository
        extends JpaRepository<MonthlySnapshot, Long> {
    List<MonthlySnapshot> findByUserIdOrderByYearDescMonthDesc(Long userId);
    Optional<MonthlySnapshot> findByUserIdAndMonthAndYear(Long userId,
                                                          Integer month,
                                                          Integer year);
}