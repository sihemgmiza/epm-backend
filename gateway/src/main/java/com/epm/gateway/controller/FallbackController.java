package com.epm.gateway.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * Fallback controller for circuit breaker scenarios.
 * Provides graceful degradation when downstream services are unavailable.
 */
@RestController
@RequestMapping("/fallback")
public class FallbackController {

    private static final Logger log = LoggerFactory.getLogger(FallbackController.class);

    @RequestMapping("/{serviceName}")
    public Mono<ResponseEntity<FallbackResponse>> fallback(
            @PathVariable String serviceName,
            @RequestHeader(value = "X-Correlation-Id", required = false) String correlationId) {
        
        log.warn("Fallback triggered for service: {} [correlationId={}]", serviceName, correlationId);
        
        String userMessage = getServiceFriendlyName(serviceName) + " is temporarily unavailable. " +
                "Please try again in a few moments.";
        
        FallbackResponse response = new FallbackResponse(
                false,
                "SERVICE_UNAVAILABLE",
                userMessage,
                serviceName,
                correlationId,
                LocalDateTime.now(),
                30
        );
        
        return Mono.just(ResponseEntity
                .status(HttpStatus.SERVICE_UNAVAILABLE)
                .header("Retry-After", "30")
                .body(response));
    }

    @GetMapping("/health")
    public Mono<ResponseEntity<Map<String, Object>>> healthCheck() {
        return Mono.just(ResponseEntity.ok(Map.of(
                "status", "UP",
                "service", "epm-gateway",
                "timestamp", LocalDateTime.now()
        )));
    }

    private String getServiceFriendlyName(String serviceName) {
        return switch (serviceName) {
            case "user-service" -> "User authentication service";
            case "competency-service" -> "Competency management service";
            case "profile-service" -> "Employee profile service";
            case "career-service" -> "Career development service";
            case "interview-service" -> "Interview management service";
            case "talent-service" -> "Talent identification service";
            case "objective-service" -> "Objectives management service";
            case "pdi-service" -> "Development plan service";
            case "mobility-service" -> "Internal mobility service";
            case "review-service" -> "Talent review service";
            case "ram-service" -> "Risk assessment service";
            default -> "The requested service";
        };
    }

    public static class FallbackResponse {
        private boolean success;
        private String error;
        private String message;
        private String service;
        private String correlationId;
        private LocalDateTime timestamp;
        private Integer retryAfterSeconds;

        public FallbackResponse() {}

        public FallbackResponse(boolean success, String error, String message, String service,
                               String correlationId, LocalDateTime timestamp, Integer retryAfterSeconds) {
            this.success = success;
            this.error = error;
            this.message = message;
            this.service = service;
            this.correlationId = correlationId;
            this.timestamp = timestamp;
            this.retryAfterSeconds = retryAfterSeconds;
        }

        // Getters
        public boolean isSuccess() { return success; }
        public String getError() { return error; }
        public String getMessage() { return message; }
        public String getService() { return service; }
        public String getCorrelationId() { return correlationId; }
        public LocalDateTime getTimestamp() { return timestamp; }
        public Integer getRetryAfterSeconds() { return retryAfterSeconds; }
    }
}
