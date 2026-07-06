package com.fintrack.transactionservice.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class AttachTagRequest {

    @NotNull(message = "Tag ID is required")
    private Long tagId;
}