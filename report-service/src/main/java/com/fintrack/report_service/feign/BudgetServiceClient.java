package com.fintrack.report_service.feign;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;

@FeignClient(name = "budget-service")
public interface BudgetServiceClient {

    @GetMapping("/budgets/user/{userId}")
    List<BudgetDTO> getBudgetsByUser(@PathVariable Long userId);

    @lombok.Getter @lombok.Setter @lombok.NoArgsConstructor
    class BudgetDTO {
        private Long id;
        private String name;
        private java.math.BigDecimal totalLimit;
        private Integer month;
        private Integer year;
        private String status;
    }
}