package com.fintrack.transactionservice.dto.response;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

// TransactionResponse.java
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TransactionResponse {
    private Long id;
    private Long userId;
    private BigDecimal amount;
    private String type;
    private String description;
    private LocalDate date;
    private String status;
    private String categoryName;
    private List<String> tags;
    private LocalDateTime createdAt;
}

//


//


//
