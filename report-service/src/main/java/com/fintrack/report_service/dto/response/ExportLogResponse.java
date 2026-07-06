package com.fintrack.report_service.dto.response;

import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ExportLogResponse {
    private Long id;
    private Long reportId;
    private Long userId;
    private String exportFormat;
    private LocalDateTime exportedAt;
}