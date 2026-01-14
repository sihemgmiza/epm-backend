package com.epm.talent;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication(scanBasePackages = {"com.epm.talent", "com.epm.common"})
@EntityScan(basePackages = {"com.epm.talent.entity", "com.epm.common.entity"})
@EnableJpaRepositories(basePackages = {"com.epm.talent.repository"})
@EnableCaching
@EnableJpaAuditing
public class TalentServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(TalentServiceApplication.class, args);
    }
}
