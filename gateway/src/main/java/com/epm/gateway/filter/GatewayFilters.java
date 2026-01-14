package com.epm.gateway.filter;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpHeaders;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

/**
 * Global filter that adds correlation ID to all requests for distributed tracing.
 */
@Component
class CorrelationIdFilter implements GlobalFilter, Ordered {

    private static final Logger log = LoggerFactory.getLogger(CorrelationIdFilter.class);

    private static final String CORRELATION_ID_HEADER = "X-Correlation-Id";
    private static final String REQUEST_ID_HEADER = "X-Request-Id";

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        
        // Get or generate correlation ID
        String correlationId = request.getHeaders().getFirst(CORRELATION_ID_HEADER);
        if (correlationId == null || correlationId.isBlank()) {
            correlationId = UUID.randomUUID().toString();
        }
        
        // Generate request ID
        String requestId = UUID.randomUUID().toString();
        
        // Add headers to request
        final String finalCorrelationId = correlationId;
        ServerHttpRequest mutatedRequest = request.mutate()
                .header(CORRELATION_ID_HEADER, correlationId)
                .header(REQUEST_ID_HEADER, requestId)
                .build();
        
        // Add headers to response
        ServerHttpResponse response = exchange.getResponse();
        response.getHeaders().add(CORRELATION_ID_HEADER, correlationId);
        response.getHeaders().add(REQUEST_ID_HEADER, requestId);
        
        return chain.filter(exchange.mutate().request(mutatedRequest).build())
                .doOnSuccess(v -> log.debug("Request {} completed with correlation {}", 
                        requestId, finalCorrelationId));
    }

    @Override
    public int getOrder() {
        return Ordered.HIGHEST_PRECEDENCE;
    }
}

/**
 * Global filter that logs all requests and responses with timing information.
 */
@Component
class RequestLoggingFilter implements GlobalFilter, Ordered {

    private static final Logger log = LoggerFactory.getLogger(RequestLoggingFilter.class);

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        
        String method = request.getMethod().name();
        String path = request.getPath().value();
        String clientIp = getClientIp(request);
        String correlationId = request.getHeaders().getFirst("X-Correlation-Id");
        
        Instant startTime = Instant.now();
        
        log.info("Incoming request: {} {} from {} [correlationId={}]", 
                method, path, clientIp, correlationId);
        
        return chain.filter(exchange)
                .doOnSuccess(v -> {
                    Duration duration = Duration.between(startTime, Instant.now());
                    int statusCode = exchange.getResponse().getStatusCode() != null ? 
                            exchange.getResponse().getStatusCode().value() : 0;
                    
                    log.info("Completed request: {} {} - {} in {}ms [correlationId={}]",
                            method, path, statusCode, duration.toMillis(), correlationId);
                })
                .doOnError(error -> {
                    Duration duration = Duration.between(startTime, Instant.now());
                    log.error("Failed request: {} {} - {} in {}ms [correlationId={}]",
                            method, path, error.getMessage(), duration.toMillis(), correlationId);
                });
    }

    private String getClientIp(ServerHttpRequest request) {
        HttpHeaders headers = request.getHeaders();
        
        // Check for forwarded headers (proxy/load balancer)
        String forwardedFor = headers.getFirst("X-Forwarded-For");
        if (forwardedFor != null && !forwardedFor.isBlank()) {
            return forwardedFor.split(",")[0].trim();
        }
        
        String realIp = headers.getFirst("X-Real-IP");
        if (realIp != null && !realIp.isBlank()) {
            return realIp;
        }
        
        // Fall back to remote address
        return request.getRemoteAddress() != null ? 
                request.getRemoteAddress().getAddress().getHostAddress() : "unknown";
    }

    @Override
    public int getOrder() {
        return Ordered.HIGHEST_PRECEDENCE + 1;
    }
}

/**
 * Global filter for adding security headers to responses.
 */
@Component
class SecurityHeadersFilter implements GlobalFilter, Ordered {

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        return chain.filter(exchange).then(Mono.fromRunnable(() -> {
            HttpHeaders headers = exchange.getResponse().getHeaders();
            
            // Security headers
            headers.add("X-Content-Type-Options", "nosniff");
            headers.add("X-Frame-Options", "DENY");
            headers.add("X-XSS-Protection", "1; mode=block");
            headers.add("Strict-Transport-Security", "max-age=31536000; includeSubDomains");
            headers.add("Referrer-Policy", "strict-origin-when-cross-origin");
            headers.add("Content-Security-Policy", 
                    "default-src 'self'; script-src 'self'; style-src 'self' 'unsafe-inline'");
            
            // Cache control for API responses
            String path = exchange.getRequest().getPath().value();
            if (path.startsWith("/api/")) {
                headers.add("Cache-Control", "no-store, no-cache, must-revalidate, max-age=0");
                headers.add("Pragma", "no-cache");
            }
        }));
    }

    @Override
    public int getOrder() {
        return Ordered.LOWEST_PRECEDENCE;
    }
}

/**
 * Simple in-memory rate limiter for demonstration.
 * In production, use Redis-based rate limiting with RedisRateLimiter.
 */
@Component
class RateLimitingFilter implements GlobalFilter, Ordered {

    private static final Logger log = LoggerFactory.getLogger(RateLimitingFilter.class);

    private final java.util.concurrent.ConcurrentHashMap<String, RateLimitState> rateLimitMap 
            = new java.util.concurrent.ConcurrentHashMap<>();
    
    private static final int REQUESTS_PER_MINUTE = 100;
    private static final long WINDOW_SIZE_MS = 60_000;

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        String clientKey = getClientKey(request);
        
        RateLimitState state = rateLimitMap.compute(clientKey, (key, existing) -> {
            long now = System.currentTimeMillis();
            
            if (existing == null || now - existing.windowStart > WINDOW_SIZE_MS) {
                return new RateLimitState(now, 1);
            }
            
            return new RateLimitState(existing.windowStart, existing.count + 1);
        });
        
        // Add rate limit headers
        exchange.getResponse().getHeaders().add("X-RateLimit-Limit", String.valueOf(REQUESTS_PER_MINUTE));
        exchange.getResponse().getHeaders().add("X-RateLimit-Remaining", 
                String.valueOf(Math.max(0, REQUESTS_PER_MINUTE - state.count)));
        
        if (state.count > REQUESTS_PER_MINUTE) {
            log.warn("Rate limit exceeded for client: {}", clientKey);
            exchange.getResponse().setStatusCode(org.springframework.http.HttpStatus.TOO_MANY_REQUESTS);
            exchange.getResponse().getHeaders().add("X-RateLimit-Retry-After", 
                    String.valueOf((WINDOW_SIZE_MS - (System.currentTimeMillis() - state.windowStart)) / 1000));
            return exchange.getResponse().setComplete();
        }
        
        return chain.filter(exchange);
    }

    private String getClientKey(ServerHttpRequest request) {
        // Use JWT subject if available, otherwise IP address
        String auth = request.getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
        if (auth != null && auth.startsWith("Bearer ")) {
            // In production, decode JWT and extract subject
            return "jwt:" + auth.hashCode();
        }
        
        return "ip:" + (request.getRemoteAddress() != null ? 
                request.getRemoteAddress().getAddress().getHostAddress() : "unknown");
    }

    @Override
    public int getOrder() {
        return Ordered.HIGHEST_PRECEDENCE + 2;
    }

    private record RateLimitState(long windowStart, int count) {}
}
