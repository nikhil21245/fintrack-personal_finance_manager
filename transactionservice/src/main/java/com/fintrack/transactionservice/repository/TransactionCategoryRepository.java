package com.fintrack.transactionservice.repository;

import com.fintrack.transactionservice.entity.TransactionCategory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TransactionCategoryRepository
        extends JpaRepository<TransactionCategory, Long> {
    List<TransactionCategory> findByTransactionId(Long transactionId);
    Optional<TransactionCategory> findByTransactionIdAndCategoryId(
            Long transactionId, Long categoryId);
}
