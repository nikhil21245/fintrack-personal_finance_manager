package com.fintrack.budget_service.repository;

import com.fintrack.budget_service.entity.Budget;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

// BudgetRepository.java
public interface BudgetRepository extends JpaRepository<Budget, Long> {
    List<Budget> findByUserId(Long userId);
    Optional<Budget> findByUserIdAndMonthAndYear(Long userId, Integer month, Integer year);
    Optional<Budget> findByUserIdAndStatus(Long userId, Budget.BudgetStatus status);
}







// SavingsContributionRepository.java
