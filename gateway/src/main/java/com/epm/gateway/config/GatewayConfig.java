package com.epm.gateway.config;

import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.reactive.CorsWebFilter;
import org.springframework.web.cors.reactive.UrlBasedCorsConfigurationSource;

import java.util.Arrays;
import java.util.List;

@Configuration
public class GatewayConfig {

    // ==================== ROUTE CONFIGURATION ====================

    @Bean
    public RouteLocator customRouteLocator(RouteLocatorBuilder builder) {
        return builder.routes()
                
                // User Service Routes
                .route("user-service", r -> r
                        .path("/api/v1/users/**", "/api/v1/auth/**", "/api/v1/roles/**")
                        .filters(f -> f
                                .stripPrefix(0)
                                .addRequestHeader("X-Gateway-Source", "epm-gateway")
                                .retry(config -> config
                                        .setRetries(3)
                                        .setMethods(HttpMethod.GET))
                                .circuitBreaker(config -> config
                                        .setName("userServiceCircuitBreaker")
                                        .setFallbackUri("forward:/fallback/user-service")))
                        .uri("lb://user-service"))
                
                // Competency Service Routes
                .route("competency-service", r -> r
                        .path("/api/v1/competencies/**", "/api/v1/competency-domains/**", 
                              "/api/v1/competency-levels/**")
                        .filters(f -> f
                                .stripPrefix(0)
                                .addRequestHeader("X-Gateway-Source", "epm-gateway")
                                .retry(config -> config.setRetries(3).setMethods(HttpMethod.GET))
                                .circuitBreaker(config -> config
                                        .setName("competencyServiceCircuitBreaker")
                                        .setFallbackUri("forward:/fallback/competency-service")))
                        .uri("lb://competency-service"))
                
                // Profile Service Routes
                .route("profile-service", r -> r
                        .path("/api/v1/employees/**", "/api/v1/employee-competencies/**",
                              "/api/v1/employee-positions/**")
                        .filters(f -> f
                                .stripPrefix(0)
                                .addRequestHeader("X-Gateway-Source", "epm-gateway")
                                .retry(config -> config.setRetries(3).setMethods(HttpMethod.GET))
                                .circuitBreaker(config -> config
                                        .setName("profileServiceCircuitBreaker")
                                        .setFallbackUri("forward:/fallback/profile-service")))
                        .uri("lb://profile-service"))
                
                // Career Service Routes (Career Ladders & Gap Analysis)
                .route("career-service", r -> r
                        .path("/api/v1/career-ladders/**", "/api/v1/career-steps/**",
                              "/api/v1/career-paths/**", "/api/v1/gap-analysis/**")
                        .filters(f -> f
                                .stripPrefix(0)
                                .addRequestHeader("X-Gateway-Source", "epm-gateway")
                                .retry(config -> config.setRetries(3).setMethods(HttpMethod.GET))
                                .circuitBreaker(config -> config
                                        .setName("careerServiceCircuitBreaker")
                                        .setFallbackUri("forward:/fallback/career-service")))
                        .uri("lb://career-service"))
                
                // Interview Service Routes (Interview Campaigns)
                .route("interview-service", r -> r
                        .path("/api/v1/interview-campaigns/**", "/api/v1/interviews/**",
                              "/api/v1/interview-templates/**", "/api/v1/evaluations/**")
                        .filters(f -> f
                                .stripPrefix(0)
                                .addRequestHeader("X-Gateway-Source", "epm-gateway")
                                .retry(config -> config.setRetries(3).setMethods(HttpMethod.GET))
                                .circuitBreaker(config -> config
                                        .setName("interviewServiceCircuitBreaker")
                                        .setFallbackUri("forward:/fallback/interview-service")))
                        .uri("lb://interview-service"))
                
                // Talent Service Routes (Key Persons)
                .route("talent-service", r -> r
                        .path("/api/v1/key-persons/**", "/api/v1/key-person-scoring/**",
                              "/api/v1/talent-analytics/**")
                        .filters(f -> f
                                .stripPrefix(0)
                                .addRequestHeader("X-Gateway-Source", "epm-gateway")
                                .retry(config -> config.setRetries(3).setMethods(HttpMethod.GET))
                                .circuitBreaker(config -> config
                                        .setName("talentServiceCircuitBreaker")
                                        .setFallbackUri("forward:/fallback/talent-service")))
                        .uri("lb://talent-service"))
                
                // Objective Service Routes (SMART Objectives & OKRs)
                .route("objective-service", r -> r
                        .path("/api/v1/objectives/**", "/api/v1/okrs/**",
                              "/api/v1/objective-templates/**", "/api/v1/objective-cascades/**")
                        .filters(f -> f
                                .stripPrefix(0)
                                .addRequestHeader("X-Gateway-Source", "epm-gateway")
                                .retry(config -> config.setRetries(3).setMethods(HttpMethod.GET))
                                .circuitBreaker(config -> config
                                        .setName("objectiveServiceCircuitBreaker")
                                        .setFallbackUri("forward:/fallback/objective-service")))
                        .uri("lb://objective-service"))
                
                // PDI Service Routes (Development Plans & Training)
                .route("pdi-service", r -> r
                        .path("/api/v1/development-plans/**", "/api/v1/development-actions/**",
                              "/api/v1/training/**", "/api/v1/certifications/**")
                        .filters(f -> f
                                .stripPrefix(0)
                                .addRequestHeader("X-Gateway-Source", "epm-gateway")
                                .retry(config -> config.setRetries(3).setMethods(HttpMethod.GET))
                                .circuitBreaker(config -> config
                                        .setName("pdiServiceCircuitBreaker")
                                        .setFallbackUri("forward:/fallback/pdi-service")))
                        .uri("lb://pdi-service"))
                
                // Mobility Service Routes (Internal Mobility)
                .route("mobility-service", r -> r
                        .path("/api/v1/mobility/**", "/api/v1/job-postings/**",
                              "/api/v1/applications/**", "/api/v1/mobility-wishes/**")
                        .filters(f -> f
                                .stripPrefix(0)
                                .addRequestHeader("X-Gateway-Source", "epm-gateway")
                                .retry(config -> config.setRetries(3).setMethods(HttpMethod.GET))
                                .circuitBreaker(config -> config
                                        .setName("mobilityServiceCircuitBreaker")
                                        .setFallbackUri("forward:/fallback/mobility-service")))
                        .uri("lb://mobility-service"))
                
                // Review Service Routes (Talent Review & 9-Box)
                .route("review-service", r -> r
                        .path("/api/v1/talent-reviews/**", "/api/v1/talent-assessments/**",
                              "/api/v1/calibration/**", "/api/v1/succession/**",
                              "/api/v1/talent-pools/**")
                        .filters(f -> f
                                .stripPrefix(0)
                                .addRequestHeader("X-Gateway-Source", "epm-gateway")
                                .retry(config -> config.setRetries(3).setMethods(HttpMethod.GET))
                                .circuitBreaker(config -> config
                                        .setName("reviewServiceCircuitBreaker")
                                        .setFallbackUri("forward:/fallback/review-service")))
                        .uri("lb://review-service"))
                
                // RAM Service Routes (Risk Assessment Matrix)
                .route("ram-service", r -> r
                        .path("/api/v1/ram/**")
                        .filters(f -> f
                                .stripPrefix(0)
                                .addRequestHeader("X-Gateway-Source", "epm-gateway")
                                .retry(config -> config.setRetries(3).setMethods(HttpMethod.GET))
                                .circuitBreaker(config -> config
                                        .setName("ramServiceCircuitBreaker")
                                        .setFallbackUri("forward:/fallback/ram-service")))
                        .uri("lb://ram-service"))

                // Production Service Routes (KPIs, CRMA, Valorization)
                .route("production-service", r -> r
                        .path("/api/v1/production/**", "/api/v1/kpis/**",
                              "/api/v1/crma/**", "/api/v1/valorization/**")
                        .filters(f -> f
                                .stripPrefix(0)
                                .addRequestHeader("X-Gateway-Source", "epm-gateway")
                                .retry(config -> config.setRetries(3).setMethods(HttpMethod.GET))
                                .circuitBreaker(config -> config
                                        .setName("productionServiceCircuitBreaker")
                                        .setFallbackUri("forward:/fallback/production-service")))
                        .uri("lb://production-service"))

                // Analytics Service Routes (Dashboard & Reports)
                .route("analytics-service", r -> r
                        .path("/api/v1/analytics/**", "/api/v1/dashboard/**",
                              "/api/v1/reports/**")
                        .filters(f -> f
                                .stripPrefix(0)
                                .addRequestHeader("X-Gateway-Source", "epm-gateway")
                                .retry(config -> config.setRetries(3).setMethods(HttpMethod.GET))
                                .circuitBreaker(config -> config
                                        .setName("analyticsServiceCircuitBreaker")
                                        .setFallbackUri("forward:/fallback/analytics-service")))
                        .uri("lb://analytics-service"))

                // Workflow Service Routes (Validation Workflows)
                .route("workflow-service", r -> r
                        .path("/api/v1/workflows/**", "/api/v1/workflow-configs/**",
                              "/api/v1/delegations/**")
                        .filters(f -> f
                                .stripPrefix(0)
                                .addRequestHeader("X-Gateway-Source", "epm-gateway")
                                .retry(config -> config.setRetries(3).setMethods(HttpMethod.GET))
                                .circuitBreaker(config -> config
                                        .setName("workflowServiceCircuitBreaker")
                                        .setFallbackUri("forward:/fallback/workflow-service")))
                        .uri("lb://workflow-service"))

                // Promotion Service Routes (Step Promotions)
                .route("promotion-service", r -> r
                        .path("/api/v1/promotions/**", "/api/v1/step-promotions/**")
                        .filters(f -> f
                                .stripPrefix(0)
                                .addRequestHeader("X-Gateway-Source", "epm-gateway")
                                .retry(config -> config.setRetries(3).setMethods(HttpMethod.GET))
                                .circuitBreaker(config -> config
                                        .setName("promotionServiceCircuitBreaker")
                                        .setFallbackUri("forward:/fallback/promotion-service")))
                        .uri("lb://promotion-service"))

                // Evaluation Service Routes (Performance Evaluations)
                .route("evaluation-service", r -> r
                        .path("/api/v1/performance-evaluations/**", "/api/v1/evaluation-criteria/**")
                        .filters(f -> f
                                .stripPrefix(0)
                                .addRequestHeader("X-Gateway-Source", "epm-gateway")
                                .retry(config -> config.setRetries(3).setMethods(HttpMethod.GET))
                                .circuitBreaker(config -> config
                                        .setName("evaluationServiceCircuitBreaker")
                                        .setFallbackUri("forward:/fallback/evaluation-service")))
                        .uri("lb://evaluation-service"))

                // Department Routes (part of User Service)
                .route("department-routes", r -> r
                        .path("/api/v1/departments/**")
                        .filters(f -> f
                                .stripPrefix(0)
                                .addRequestHeader("X-Gateway-Source", "epm-gateway")
                                .retry(config -> config.setRetries(3).setMethods(HttpMethod.GET))
                                .circuitBreaker(config -> config
                                        .setName("userServiceCircuitBreaker")
                                        .setFallbackUri("forward:/fallback/user-service")))
                        .uri("lb://user-service"))

                // Health Check Route
                .route("actuator", r -> r
                        .path("/actuator/**")
                        .filters(f -> f.stripPrefix(0))
                        .uri("lb://gateway"))
                
                .build();
    }

    // ==================== CORS CONFIGURATION ====================

    @Bean
    public CorsWebFilter corsWebFilter() {
        CorsConfiguration corsConfig = new CorsConfiguration();
        corsConfig.setAllowedOrigins(Arrays.asList(
                "http://localhost:3000",      // React dev server
                "http://localhost:4200",      // Angular dev server
                "http://localhost:8080",      // Vue dev server
                "https://epm.company.com",    // Production frontend
                "https://epm-staging.company.com" // Staging frontend
        ));
        corsConfig.setMaxAge(3600L);
        corsConfig.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        corsConfig.setAllowedHeaders(List.of("*"));
        corsConfig.setExposedHeaders(Arrays.asList(
                "Authorization",
                "X-Request-Id",
                "X-Correlation-Id",
                "Content-Disposition"
        ));
        corsConfig.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", corsConfig);

        return new CorsWebFilter(source);
    }
}
