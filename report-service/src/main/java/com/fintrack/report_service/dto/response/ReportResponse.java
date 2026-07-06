package com.fintrack.report_service.dto.response;

import lombok.*;

import java.time.LocalDateTime;

// ReportGenerateRequest.java


// ReportResponse.java
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReportResponse {
    private Long id;
    private Long userId;
    private String reportType;
    private Integer month;
    private Integer year;
    private String status;
    private LocalDateTime generatedAt;
    private LocalDateTime createdAt;
}




// ExportLogResponse.java



