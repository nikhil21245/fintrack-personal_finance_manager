package com.fintrack.budget_service.repository;

import com.fintrack.budget_service.entity.SavingsGoal;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

// SavingsGoalRepository.java
public interface SavingsGoalRepository extends JpaRepository<SavingsGoal, Long> {
    List<SavingsGoal> findByUserId(Long userId);
    List<SavingsGoal> findByUserIdAndStatus(Long userId, SavingsGoal.GoalStatus status);
}