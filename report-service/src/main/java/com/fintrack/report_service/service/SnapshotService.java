package com.fintrack.report_service.service;

import com.fintrack.report_service.entity.MonthlySnapshot;
import com.fintrack.report_service.kafka.event.TransactionCreatedEvent;
import com.fintrack.report_service.repository.MonthlySnapshotRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SnapshotService {

    private final MonthlySnapshotRepository snapshotRepository;

    // Called by Kafka consumer on each transaction — keeps running totals
    public void updateRunningSnapshot(TransactionCreatedEvent event) {
        int month = event.getDate().getMonthValue();
        int year = event.getDate().getYear();

        MonthlySnapshot snapshot = snapshotRepository
                .findByUserIdAndMonthAndYear(event.getUserId(), month, year)
                .orElse(MonthlySnapshot.builder()
                        .userId(event.getUserId())
                        .month(month)
                        .year(year)
                        .totalIncome(java.math.BigDecimal.ZERO)
                        .totalExpense(java.math.BigDecimal.ZERO)
                        .netSavings(java.math.BigDecimal.ZERO)
                        .build());

        if ("INCOME".equals(event.getType())) {
            snapshot.setTotalIncome(
                    snapshot.getTotalIncome().add(event.getAmount()));
        } else {
            snapshot.setTotalExpense(
                    snapshot.getTotalExpense().add(event.getAmount()));
        }

        snapshot.setNetSavings(
                snapshot.getTotalIncome().subtract(snapshot.getTotalExpense()));

        snapshotRepository.save(snapshot);
    }

    public List<MonthlySnapshot> getSnapshotsByUser(Long userId) {
        return snapshotRepository.findByUserIdOrderByYearDescMonthDesc(userId);
    }

    public MonthlySnapshot getSnapshot(Long userId, Integer month, Integer year) {
        return snapshotRepository.findByUserIdAndMonthAndYear(userId, month, year)
                .orElseThrow(() -> new RuntimeException("Snapshot not found"));
    }
}