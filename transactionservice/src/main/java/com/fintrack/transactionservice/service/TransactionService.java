package com.fintrack.transactionservice.service;

import com.fintrack.transactionservice.dto.request.TransactionRequest;
import com.fintrack.transactionservice.dto.response.TransactionResponse;
import com.fintrack.transactionservice.dto.response.TransactionSummaryResponse;
import com.fintrack.transactionservice.entity.Category;
import com.fintrack.transactionservice.entity.Transaction;
import com.fintrack.transactionservice.entity.TransactionCategory;
import com.fintrack.transactionservice.kafka.event.TransactionCreatedEvent;
import com.fintrack.transactionservice.kafka.producer.TransactionEventProducer;
import com.fintrack.transactionservice.repository.CategoryRepository;
import com.fintrack.transactionservice.repository.TransactionCategoryRepository;
import com.fintrack.transactionservice.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TransactionService {

    private final TransactionRepository transactionRepository;
    private final TransactionCategoryRepository transactionCategoryRepository;
    private final CategoryRepository categoryRepository;
    private final TagService tagService;
    private final TransactionEventProducer eventProducer;

    public TransactionResponse create(Long userId, TransactionRequest request) {

        Transaction transaction = Transaction.builder()
                .userId(userId)
                .amount(request.getAmount())
                .type(request.getType())
                .description(request.getDescription())
                .date(request.getDate())
                .status(request.getStatus())
                .build();

        transaction = transactionRepository.save(transaction);

        // Link category if provided
        if (request.getCategoryId() != null) {
            TransactionCategory tc = TransactionCategory.builder()
                    .transactionId(transaction.getId())
                    .categoryId(request.getCategoryId())
                    .build();
            transactionCategoryRepository.save(tc);
        }

        // Publish Kafka event
        TransactionCreatedEvent event = TransactionCreatedEvent.builder()
                .transactionId(transaction.getId())
                .userId(userId)
                .amount(transaction.getAmount())
                .type(transaction.getType().name())
                .description(transaction.getDescription())
                .date(transaction.getDate())
                .categoryId(request.getCategoryId())
                .build();
        eventProducer.publishTransactionCreated(event);

        return toResponse(transaction);
    }

    public TransactionResponse getById(Long id) {
        Transaction t = transactionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Transaction not found"));
        return toResponse(t);
    }

    public List<TransactionResponse> getByUser(Long userId) {
        return transactionRepository.findByUserId(userId)
                .stream().map(this::toResponse)
                .collect(Collectors.toList());
    }

    public TransactionResponse update(Long id, TransactionRequest request) {
        Transaction t = transactionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Transaction not found"));
        t.setAmount(request.getAmount());
        t.setType(request.getType());
        t.setDescription(request.getDescription());
        t.setDate(request.getDate());
        t.setStatus(request.getStatus());
        return toResponse(transactionRepository.save(t));
    }

    public void delete(Long id) {
        transactionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Transaction not found"));
        transactionRepository.deleteById(id);
    }

    public List<TransactionResponse> filter(Long userId,
                                            LocalDate start,
                                            LocalDate end,
                                            Transaction.TransactionType type) {
        List<Transaction> transactions;

        if (start != null && end != null && type != null) {
            transactions = transactionRepository
                    .findByUserIdAndDateBetween(userId, start, end)
                    .stream()
                    .filter(t -> t.getType() == type)
                    .collect(Collectors.toList());
        } else if (start != null && end != null) {
            transactions = transactionRepository
                    .findByUserIdAndDateBetween(userId, start, end);
        } else if (type != null) {
            transactions = transactionRepository
                    .findByUserIdAndType(userId, type);
        } else {
            transactions = transactionRepository.findByUserId(userId);
        }

        return transactions.stream().map(this::toResponse).collect(Collectors.toList());
    }

    public TransactionSummaryResponse getSummary(Long userId) {
        BigDecimal totalIncome = transactionRepository
                .sumByUserIdAndType(userId, Transaction.TransactionType.INCOME);
        BigDecimal totalExpense = transactionRepository
                .sumByUserIdAndType(userId, Transaction.TransactionType.EXPENSE);

        return TransactionSummaryResponse.builder()
                .userId(userId)
                .totalIncome(totalIncome)
                .totalExpense(totalExpense)
                .netBalance(totalIncome.subtract(totalExpense))
                .build();
    }

    public List<TransactionResponse> search(Long userId, String keyword) {
        return transactionRepository
                .findByUserIdAndDescriptionContainingIgnoreCase(userId, keyword)
                .stream().map(this::toResponse)
                .collect(Collectors.toList());
    }

    private TransactionResponse toResponse(Transaction t) {
        // Get category name
        String categoryName = transactionCategoryRepository
                .findByTransactionId(t.getId())
                .stream().findFirst()
                .map(tc -> categoryRepository.findById(tc.getCategoryId())
                        .map(Category::getName).orElse(null))
                .orElse(null);

        // Get tag names
        List<String> tags = tagService.getTagNamesForTransaction(t.getId());

        return TransactionResponse.builder()
                .id(t.getId())
                .userId(t.getUserId())
                .amount(t.getAmount())
                .type(t.getType().name())
                .description(t.getDescription())
                .date(t.getDate())
                .status(t.getStatus().name())
                .categoryName(categoryName)
                .tags(tags)
                .createdAt(t.getCreatedAt())
                .build();
    }
}