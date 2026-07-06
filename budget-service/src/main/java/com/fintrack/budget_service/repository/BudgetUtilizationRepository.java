package com.fintrack.budget_service.repository;

import com.fintrack.budget_service.entity.BudgetUtilization;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

// BudgetUtilizationRepository.java
public interface BudgetUtilizationRepository extends JpaRepository<BudgetUtilization, Long> {
    Optional<BudgetUtilization> findByBudgetId(Long budgetId);
}