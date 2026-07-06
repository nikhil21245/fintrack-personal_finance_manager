package com.fintrack.transactionservice.dto.request;

import com.fintrack.transactionservice.entity.Category;
import com.fintrack.transactionservice.entity.Transaction;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

// TransactionRequest.java
@Data
public class TransactionRequest {

    @NotNull(message = "Amount is required")
    @DecimalMin(value = "0.01", message = "Amount must be greater than 0")
    private BigDecimal amount;

    @NotNull(message = "Type is required")
    private Transaction.TransactionType type;

    private String description;

    @NotNull(message = "Date is required")
    private LocalDate date;

    private Transaction.TransactionStatus status = Transaction.TransactionStatus.COMPLETED;

    private Long categoryId;   // optional at creation
}


