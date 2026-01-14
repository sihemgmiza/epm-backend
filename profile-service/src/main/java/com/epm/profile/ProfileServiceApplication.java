package com.epm.profile;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

/**
 * EPM Profile Service - Epics 2 & 4
 *
 * Gestion du profil de compétences:
 * - Compétences déclarées et validées
 * - Évaluations et Gap Analysis
 * - Badges et certifications
 * - Souhaits de mobilité et évolution
 */
@SpringBootApplication(scanBasePackages = {"com.epm.profile", "com.epm.common"})
@EntityScan(basePackages = {"com.epm.profile.entity", "com.epm.common.entity"})
@EnableJpaRepositories(basePackages = {"com.epm.profile.repository"})
public class ProfileServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(ProfileServiceApplication.class, args);
    }
}
