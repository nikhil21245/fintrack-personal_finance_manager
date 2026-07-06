package com.fintrack.budget_service.feign;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "transaction-service")
public interface TransactionServiceClient {

    // Calls GET /transactions/user/{userId}/summary in Transaction Service
    @GetMapping("/transactions/user/{userId}/summary")
    TransactionSummaryDTO getTransactionSummary(@PathVariable Long userId);

    // Inner DTO — mirrors TransactionSummaryResponse from Transaction Service
    @lombok.Getter
    @lombok.Setter
    @lombok.NoArgsConstructor
    class TransactionSummaryDTO {
        private Long userId;
        private java.math.BigDecimal totalIncome;
        private java.math.BigDecimal totalExpense;
        private java.math.BigDecimal netBalance;
    }
}