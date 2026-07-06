package com.fintrack.budget_service.repository;

import com.fintrack.budget_service.entity.BudgetCategory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

// BudgetCategoryRepository.java
public interface BudgetCategoryRepository extends JpaRepository<BudgetCategory, Long> {
    List<BudgetCategory> findByBudgetId(Long budgetId);
    Optional<BudgetCategory> findByBudgetIdAndCategoryId(Long budgetId, Long categoryId);
}