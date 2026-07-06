package com.fintrack.report_service.repository;

import com.fintrack.report_service.entity.BatchJobExecution;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface BatchJobExecutionRepository
        extends JpaRepository<BatchJobExecution, Long> {
    List<BatchJobExecution> findByJobNameOrderByStartTimeDesc(String jobName);
    Optional<BatchJobExecution> findTopByOrderByStartTimeDesc();
}