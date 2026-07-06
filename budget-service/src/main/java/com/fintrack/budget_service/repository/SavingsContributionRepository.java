package com.fintrack.budget_service.repository;

import com.fintrack.budget_service.entity.SavingsContribution;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;

public interface SavingsContributionRepository
        extends JpaRepository<SavingsContribution, Long> {
    List<SavingsContribution> findByGoalId(Long goalId);

    @Query("SELECT COALESCE(SUM(c.amount), 0) FROM SavingsContribution c " +
            "WHERE c.goalId = :goalId")
    BigDecimal sumByGoalId(@Param("goalId") Long goalId);
}
