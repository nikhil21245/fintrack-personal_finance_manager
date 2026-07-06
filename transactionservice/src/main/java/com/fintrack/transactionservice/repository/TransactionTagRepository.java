package com.fintrack.transactionservice.repository;

import com.fintrack.transactionservice.entity.TransactionTag;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TransactionTagRepository
        extends JpaRepository<TransactionTag, Long> {
    List<TransactionTag> findByTransactionId(Long transactionId);
    void deleteByTransactionIdAndTagId(Long transactionId, Long tagId);
}