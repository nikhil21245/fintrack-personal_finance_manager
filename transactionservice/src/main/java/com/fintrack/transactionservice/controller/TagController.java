package com.fintrack.transactionservice.controller;

import com.fintrack.transactionservice.dto.request.TagRequest;
import com.fintrack.transactionservice.dto.response.TagResponse;
import com.fintrack.transactionservice.service.TagService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/tags")
@RequiredArgsConstructor
public class TagController {

    private final TagService tagService;

    @PostMapping
    public ResponseEntity<TagResponse> create(
            @RequestHeader("X-User-Id") Long userId,
            @Valid @RequestBody TagRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(tagService.create(userId, request));
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<TagResponse>> getByUser(
            @PathVariable Long userId) {
        return ResponseEntity.ok(tagService.getByUser(userId));
    }
}