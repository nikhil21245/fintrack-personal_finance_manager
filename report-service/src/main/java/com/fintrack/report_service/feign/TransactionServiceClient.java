package com.fintrack.report_service.feign;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;

// TransactionServiceClient.java
@FeignClient(name = "transaction-service")
public interface TransactionServiceClient {

    @GetMapping("/transactions/user/{userId}")
    List<TransactionDTO> getTransactionsByUser(@PathVariable Long userId);

    @GetMapping("/transactions/user/{userId}/summary")
    TransactionSummaryDTO getTransactionSummary(@PathVariable Long userId);

    @lombok.Getter @lombok.Setter @lombok.NoArgsConstructor
    class TransactionDTO {
        private Long id;
        private Long userId;
        private java.math.BigDecimal amount;
        private String type;
        private String description;
        private java.time.LocalDate date;
        private String categoryName;
    }

    @lombok.Getter @lombok.Setter @lombok.NoArgsConstructor
    class TransactionSummaryDTO {
        private Long userId;
        private java.math.BigDecimal totalIncome;
        private java.math.BigDecimal totalExpense;
        private java.math.BigDecimal netBalance;
    }
}

// BudgetServiceClient.java
