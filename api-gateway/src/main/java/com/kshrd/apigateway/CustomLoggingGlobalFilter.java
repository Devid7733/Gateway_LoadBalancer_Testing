package com.kshrd.apigateway;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.UUID;

@Component
public class CustomLoggingGlobalFilter implements GlobalFilter, Ordered {

    private static final Logger logger = LoggerFactory.getLogger(CustomLoggingGlobalFilter.class);
    private static final String START_TIME_ATTR = "startTime";

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        // 1. PRE-FILTER LOGIC (Runs BEFORE forwarding request downstream)
        String transactionId = UUID.randomUUID().toString();
        long startTime = System.currentTimeMillis();

        exchange.getAttributes().put(START_TIME_ATTR, startTime);

        ServerHttpRequest mutatedRequest = exchange.getRequest().mutate()
                .header("X-Transaction-ID", transactionId)
                .build();

        ServerWebExchange mutatedExchange = exchange.mutate().request(mutatedRequest).build();

        logger.info("[PRE] Request path: {} | Assigned ID: {}",
                mutatedExchange.getRequest().getPath(), transactionId);

        // 2. CHAIN FORWARDING & POST-FILTER LOGIC (Runs AFTER downstream responds)

        return chain.filter(mutatedExchange).then(Mono.fromRunnable(() -> {
            Long savedStartTime = mutatedExchange.getAttribute(START_TIME_ATTR);
            if (savedStartTime != null) {
                long duration = System.currentTimeMillis() - savedStartTime;

                // ONLY add the header if the response hasn't already been committed/closed
                if (!mutatedExchange.getResponse().isCommitted()) {
                    mutatedExchange.getResponse().getHeaders().add("X-Transaction-ID", transactionId);
                }

                logger.info("[POST] Response sent for path: {} | HTTP Status: {} | Execution Time: {}ms",
                        mutatedExchange.getRequest().getPath(),
                        mutatedExchange.getResponse().getStatusCode(),
                        duration);
            }
        }));
    }

    @Override
    public int getOrder() {
        return -1;
    }
}
