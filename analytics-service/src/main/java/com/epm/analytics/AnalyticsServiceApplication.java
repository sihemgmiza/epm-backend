package com.epm.analytics;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.scheduling.annotation.EnableAsync;

/**
 * EPM Analytics Service - Epic 8
 * Reporting & Analytics
 * Port: 8084
 */
@SpringBootApplication(scanBasePackages = {"com.epm.analytics", "com.epm.common"})
@EntityScan(basePackages = {"com.epm.analytics.entity", "com.epm.common.entity"})
@EnableJpaRepositories(basePackages = {"com.epm.analytics.repository"})
@EnableJpaAuditing
@EnableAsync
@EnableCaching
public class AnalyticsServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(AnalyticsServiceApplication.class, args);
    }
}
