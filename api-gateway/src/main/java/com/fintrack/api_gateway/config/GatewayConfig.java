package com.fintrack.api_gateway.config;



import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class GatewayConfig {

    @Bean
    public RouteLocator routes(RouteLocatorBuilder builder) {
        return builder.routes()

                // Auth Service — all /auth/** requests
                .route("auth-service", r -> r
                        .path("/auth/**")
                        .uri("lb://auth-service"))      // lb = load balanced via Eureka

                // Transaction Service
                .route("transaction-service", r -> r
                        .path("/transactions/**", "/categories/**", "/tags/**")
                        .uri("lb://transaction-service"))

                // Budget Service
                .route("budget-service", r -> r
                        .path("/budgets/**", "/savings-goals/**")
                        .uri("lb://budget-service"))

                // Report Service
                .route("report-service", r -> r
                        .path("/reports/**")
                        .uri("lb://report-service"))

                // Alert Service
                .route("alert-service", r -> r
                        .path("/alerts/**", "/alert-rules/**",
                                "/notification-preferences/**",
                                "/notification-logs/**", "/anomalies/**")
                        .uri("lb://alert-service"))

                .build();
    }
}