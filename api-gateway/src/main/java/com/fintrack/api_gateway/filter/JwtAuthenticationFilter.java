package com.fintrack.api_gateway.filter;



import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class JwtAuthenticationFilter implements GlobalFilter, Ordered {

    private final WebClient webClient;

    @Value("#{'${public.endpoints}'.split(',')}")
    private List<String> publicEndpoints;

    @Override
    public int getOrder() {
        return -1;   // Run before all other filters
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {

        String path = exchange.getRequest().getURI().getPath();

        // 1. Check if this is a public endpoint — skip JWT check
        if (isPublicEndpoint(path)) {
            return chain.filter(exchange);
        }

        // 2. Extract Authorization header
        String authHeader = exchange.getRequest()
                .getHeaders()
                .getFirst(HttpHeaders.AUTHORIZATION);

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            log.warn("Missing or invalid Authorization header for path: {}", path);
            exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
            return exchange.getResponse().setComplete();
        }

        String token = authHeader.substring(7);   // Remove "Bearer " prefix

        // 3. Call Auth Service to validate token
        return webClient.post()
                .uri("/auth/validate-token?token=" + token)
                .retrieve()
                .bodyToMono(TokenValidationResponse.class)
                .flatMap(response -> {

                    if (!response.isValid()) {
                        log.warn("Invalid token for path: {}", path);
                        exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
                        return exchange.getResponse().setComplete();
                    }

                    // 4. Token valid — inject user info as headers for downstream services
                    ServerWebExchange modifiedExchange = exchange.mutate()
                            .request(exchange.getRequest().mutate()
                                    .header("X-User-Id", String.valueOf(response.getUserId()))
                                    .header("X-User-Role", response.getRole())
                                    .header("X-User-Email", response.getEmail())
                                    .build())
                            .build();

                    log.info("Request authorized for userId: {} path: {}",
                            response.getUserId(), path);

                    return chain.filter(modifiedExchange);
                })
                .onErrorResume(error -> {
                    // Auth Service down or error
                    log.error("Auth service error: {}", error.getMessage());
                    exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
                    return exchange.getResponse().setComplete();
                });
    }

    private boolean isPublicEndpoint(String path) {
        return publicEndpoints.stream()
                .anyMatch(path::startsWith);
    }

    // Inner DTO — matches Auth Service TokenValidationResponse
    @lombok.Getter
    @lombok.Setter
    @lombok.NoArgsConstructor
    static class TokenValidationResponse {
        private boolean valid;
        private Long userId;
        private String email;
        private String role;
    }
}