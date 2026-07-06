package com.fintrack.report_service.batch;


import com.fintrack.report_service.entity.ReportItem;
import com.fintrack.report_service.feign.TransactionServiceClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
@Slf4j
public class ReportItemProcessor implements
        ItemProcessor<TransactionServiceClient.TransactionDTO, ReportItem> {

    private Long reportId;

    public void setReportId(Long reportId) {
        this.reportId = reportId;
    }

    @Override
    public ReportItem process(TransactionServiceClient.TransactionDTO transaction) {

        // Transform each transaction into a ReportItem
        boolean isExpense = "EXPENSE".equals(transaction.getType());

        ReportItem item = ReportItem.builder()
                .reportId(reportId)
                .categoryName(transaction.getCategoryName() != null
                        ? transaction.getCategoryName() : "Uncategorized")
                .totalSpent(isExpense ? transaction.getAmount() : BigDecimal.ZERO)
                .totalIncome(!isExpense ? transaction.getAmount() : BigDecimal.ZERO)
                .transactionCount(1)
                .build();

        log.debug("Processed transaction {} into ReportItem", transaction.getId());
        return item;
    }
}