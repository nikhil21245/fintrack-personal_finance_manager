package com.fintrack.report_service.batch;

import com.fintrack.report_service.entity.ReportItem;
import com.fintrack.report_service.repository.ReportItemRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.item.Chunk;
import org.springframework.batch.item.ItemWriter;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Component
@RequiredArgsConstructor
@Slf4j
public class ReportItemWriter implements ItemWriter<ReportItem> {

    private final ReportItemRepository reportItemRepository;

    @Override
    public void write(Chunk<? extends ReportItem> chunk) {

        // Aggregate items by category before saving
        Map<String, ReportItem> aggregated = new HashMap<>();

        for (ReportItem item : chunk.getItems()) {
            String key = item.getCategoryName();

            if (aggregated.containsKey(key)) {
                ReportItem existing = aggregated.get(key);
                existing.setTotalSpent(
                        existing.getTotalSpent().add(item.getTotalSpent()));
                existing.setTotalIncome(
                        existing.getTotalIncome().add(item.getTotalIncome()));
                existing.setTransactionCount(
                        existing.getTransactionCount() + 1);
            } else {
                aggregated.put(key, item);
            }
        }

        reportItemRepository.saveAll(aggregated.values());
        log.info("Wrote {} aggregated report items", aggregated.size());
    }
}