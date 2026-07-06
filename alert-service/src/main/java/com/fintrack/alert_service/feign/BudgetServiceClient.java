package com.fintrack.alert_service.feign;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import java.math.BigDecimal;

@FeignClient(name = "budget-service")
public interface BudgetServiceClient {

    @GetMapping("/budgets/user/{userId}/active")
    BudgetDTO getActiveBudget(@PathVariable Long userId);

    @lombok.Getter
    @lombok.Setter
    @lombok.NoArgsConstructor
    class BudgetDTO {
        private Long id;
        private Long userId;
        private String name;
        private BigDecimal totalLimit;
        private Integer month;
        private Integer year;
        private String status;
    }
}