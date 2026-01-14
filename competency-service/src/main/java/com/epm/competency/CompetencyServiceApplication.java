package com.epm.competency;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * EPM Competency Service - Epics 1 & 11
 *
 * Gestion du référentiel des compétences:
 * - Catégories et domaines de compétences
 * - Compétences et niveaux
 * - Intégration Odoo pour import timesheets
 * - Mapping tags/compétences
 * - Calcul HHI (Herfindahl-Hirschman Index)
 */
@SpringBootApplication(scanBasePackages = {"com.epm.competency", "com.epm.common"})
@EntityScan(basePackages = {"com.epm.competency.entity", "com.epm.common.entity"})
@EnableJpaRepositories(basePackages = {"com.epm.competency.repository"})
@EnableJpaAuditing
@EnableCaching
@EnableAsync
@EnableScheduling
public class CompetencyServiceApplication {
    
    public static void main(String[] args) {
        SpringApplication.run(CompetencyServiceApplication.class, args);
    }
}
