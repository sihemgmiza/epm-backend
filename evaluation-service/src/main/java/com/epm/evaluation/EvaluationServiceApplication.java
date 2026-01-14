package com.epm.evaluation;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * EPM Evaluation Service - Epic 16
 * Évaluation Matrice Individuelle
 * Port: 8090
 */
@SpringBootApplication(scanBasePackages = {"com.epm.evaluation", "com.epm.common"})
@EntityScan(basePackages = {"com.epm.evaluation.entity", "com.epm.common.entity"})
@EnableJpaRepositories(basePackages = {"com.epm.evaluation.repository"})
@EnableJpaAuditing
@EnableAsync
@EnableScheduling
public class EvaluationServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(EvaluationServiceApplication.class, args);
    }
}
