package com.epm.promotion;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.scheduling.annotation.EnableAsync;

/**
 * EPM Promotion Service - Epic 17
 * Promotion Step Ladder
 * Port: 8091
 */
@SpringBootApplication(scanBasePackages = {"com.epm.promotion", "com.epm.common"})
@EntityScan(basePackages = {"com.epm.promotion.entity", "com.epm.common.entity"})
@EnableJpaRepositories(basePackages = {"com.epm.promotion.repository"})
@EnableJpaAuditing
@EnableAsync
public class PromotionServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(PromotionServiceApplication.class, args);
    }
}
