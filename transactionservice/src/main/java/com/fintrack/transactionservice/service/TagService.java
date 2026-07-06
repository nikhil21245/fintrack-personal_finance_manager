package com.fintrack.transactionservice.service;

import com.fintrack.transactionservice.dto.request.TagRequest;
import com.fintrack.transactionservice.dto.response.TagResponse;
import com.fintrack.transactionservice.entity.Tag;
import com.fintrack.transactionservice.entity.TransactionTag;
import com.fintrack.transactionservice.repository.TagRepository;
import com.fintrack.transactionservice.repository.TransactionTagRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TagService {

    private final TagRepository tagRepository;
    private final TransactionTagRepository transactionTagRepository;

    public TagResponse create(Long userId, TagRequest request) {
        Tag tag = Tag.builder()
                .userId(userId)
                .tagName(request.getTagName())
                .colorCode(request.getColorCode())
                .build();
        return toResponse(tagRepository.save(tag));
    }

    public List<TagResponse> getByUser(Long userId) {
        return tagRepository.findByUserId(userId)
                .stream().map(this::toResponse)
                .collect(Collectors.toList());
    }

    public void attachToTransaction(Long transactionId, Long tagId) {
        TransactionTag transactionTag = TransactionTag.builder()
                .transactionId(transactionId)
                .tagId(tagId)
                .build();
        transactionTagRepository.save(transactionTag);
    }

    public List<String> getTagNamesForTransaction(Long transactionId) {
        return transactionTagRepository
                .findByTransactionId(transactionId)
                .stream()
                .map(tt -> tagRepository.findById(tt.getTagId())
                        .map(Tag::getTagName).orElse("Unknown"))
                .collect(Collectors.toList());
    }

    private TagResponse toResponse(Tag tag) {
        return TagResponse.builder()
                .id(tag.getId())
                .tagName(tag.getTagName())
                .colorCode(tag.getColorCode())
                .build();
    }
}