package com.epm.production;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * EPM Production Service - Epic 18
 * Production Monitoring: CRMA, KPIs, Valorisation
 * Port: 8092
 */
@SpringBootApplication(scanBasePackages = {"com.epm.production", "com.epm.common"})
@EntityScan(basePackages = {"com.epm.production.entity", "com.epm.common.entity"})
@EnableJpaRepositories(basePackages = {"com.epm.production.repository"})
@EnableJpaAuditing
@EnableAsync
@EnableScheduling
public class ProductionServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(ProductionServiceApplication.class, args);
    }
}
