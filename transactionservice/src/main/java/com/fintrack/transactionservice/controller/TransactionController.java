package com.fintrack.transactionservice.controller;

import com.fintrack.transactionservice.dto.request.AttachTagRequest;
import com.fintrack.transactionservice.dto.request.TransactionRequest;
import com.fintrack.transactionservice.dto.response.TransactionResponse;
import com.fintrack.transactionservice.dto.response.TransactionSummaryResponse;
import com.fintrack.transactionservice.entity.Transaction;
import com.fintrack.transactionservice.service.TagService;
import com.fintrack.transactionservice.service.TransactionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/transactions")
@RequiredArgsConstructor
public class TransactionController {

    private final TransactionService transactionService;
    private final TagService tagService;

    @PostMapping
    public ResponseEntity<TransactionResponse> create(
            @RequestHeader("X-User-Id") Long userId,
            @Valid @RequestBody TransactionRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(transactionService.create(userId, request));
    }

    @GetMapping("/{id}")
    public ResponseEntity<TransactionResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(transactionService.getById(id));
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<TransactionResponse>> getByUser(
            @PathVariable Long userId) {
        return ResponseEntity.ok(transactionService.getByUser(userId));
    }

    @PutMapping("/{id}")
    public ResponseEntity<TransactionResponse> update(
            @PathVariable Long id,
            @Valid @RequestBody TransactionRequest request) {
        return ResponseEntity.ok(transactionService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> delete(@PathVariable Long id) {
        transactionService.delete(id);
        return ResponseEntity.ok("Transaction deleted");
    }

    @GetMapping("/user/{userId}/filter")
    public ResponseEntity<List<TransactionResponse>> filter(
            @PathVariable Long userId,
            @RequestParam(required = false) LocalDate start,
            @RequestParam(required = false) LocalDate end,
            @RequestParam(required = false) Transaction.TransactionType type) {
        return ResponseEntity.ok(transactionService.filter(userId, start, end, type));
    }

    @GetMapping("/user/{userId}/summary")
    public ResponseEntity<TransactionSummaryResponse> getSummary(
            @PathVariable Long userId) {
        return ResponseEntity.ok(transactionService.getSummary(userId));
    }

    @GetMapping("/user/{userId}/search")
    public ResponseEntity<List<TransactionResponse>> search(
            @PathVariable Long userId,
            @RequestParam String keyword) {
        return ResponseEntity.ok(transactionService.search(userId, keyword));
    }

    @PostMapping("/{id}/tags")
    public ResponseEntity<String> attachTag(
            @PathVariable Long id,
            @RequestBody AttachTagRequest request) {
        tagService.attachToTransaction(id, request.getTagId());
        return ResponseEntity.ok("Tag attached");
    }
}