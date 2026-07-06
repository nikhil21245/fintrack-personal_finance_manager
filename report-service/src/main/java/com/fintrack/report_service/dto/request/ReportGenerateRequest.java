package com.fintrack.report_service.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ReportGenerateRequest {
    @NotNull
    private Long userId;
}