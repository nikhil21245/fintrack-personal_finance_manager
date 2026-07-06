package com.fintrack.report_service.batch;



import com.fintrack.report_service.feign.TransactionServiceClient;
import com.fintrack.report_service.repository.ReportRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.item.ItemReader;
import org.springframework.stereotype.Component;

import java.util.Iterator;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class ReportItemReader implements
        ItemReader<TransactionServiceClient.TransactionDTO> {

    private final TransactionServiceClient transactionServiceClient;
    private final ReportRepository reportRepository;

    private Iterator<TransactionServiceClient.TransactionDTO> iterator;
    private Long currentUserId;

    // Called by batch job with userId set via JobParameters
    public void setUserId(Long userId) {
        this.currentUserId = userId;
        List<TransactionServiceClient.TransactionDTO> transactions =
                transactionServiceClient.getTransactionsByUser(userId);
        this.iterator = transactions.iterator();
        log.info("Reader loaded {} transactions for userId: {}",
                transactions.size(), userId);
    }

    @Override
    public TransactionServiceClient.TransactionDTO read() {
        if (iterator != null && iterator.hasNext()) {
            return iterator.next();
        }
        return null;   // null signals Spring Batch that reading is complete
    }
}