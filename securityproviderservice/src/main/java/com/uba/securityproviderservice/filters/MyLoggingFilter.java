package com.uba.securityproviderservice.filters;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpHeaders;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

@Component
public class MyLoggingFilter implements GlobalFilter, Ordered {
    final Logger logger = LoggerFactory.getLogger(MyLoggingFilter.class);

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        HttpHeaders header = exchange.getRequest().getHeaders();
        String path = exchange.getRequest().getPath().toString();
        String host = header.getFirst("Host");

        logger.info("Incoming request path: {}, Host: {}", path, host);

        if (path.startsWith("/hello") || 
            path.startsWith("/welcome") || 
            path.startsWith("/api/doctors") || 
            path.startsWith("/api/hospitals") || 
            path.startsWith("/api/hospitals-security") || 
            path.startsWith("/api/hospitals-balanced") ||
            path.startsWith("/api/hospitals-balanced-gateway") ||
            path.startsWith("/api/hospitals-feign") ||
            path.startsWith("/api/hospitals-feign-interceptor") ||
            path.startsWith("/api/hospitals-feign-relay")) {
            logger.info("Request matches configured secured paths.");
        } else if (path.startsWith("/actuator/health")) {
            logger.info("Request matches actuator health path.");
        } else {
            logger.warn("Request does NOT match any configured path.");
        }

        // Continue with the filter chain
        return chain.filter(exchange)
                .doOnSuccess(aVoid -> {
                    // This runs after the request is processed successfully
                    ServerHttpResponse httpResponse = exchange.getResponse();
                    HttpHeaders headers = httpResponse.getHeaders();
                    headers.add("post_header", "this header is added by post filter");
                    logger.info("Post Global Filter - Request completed successfully");
                })
                .doOnError(error -> {
                    // This runs if there's an error during request processing
                    logger.error("Error during request processing: {}", error.getMessage(), error);
                    ServerHttpResponse httpResponse = exchange.getResponse();
                    HttpHeaders headers = httpResponse.getHeaders();
                    headers.add("post_header", "this header is added by post filter");
                    logger.info("Post Global Filter - Request completed with error");
                });
    }

    @Override
    public int getOrder() {
        // You can set the order of this filter (lower numbers run first)
        return -1; // Runs before other filters
    }
}