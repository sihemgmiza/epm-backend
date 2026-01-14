package com.epm.objective;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication(scanBasePackages = {"com.epm.objective", "com.epm.common"})
@EntityScan(basePackages = {"com.epm.objective.entity", "com.epm.common.entity"})
@EnableJpaRepositories(basePackages = {"com.epm.objective.repository"})
@EnableCaching
@EnableScheduling
public class ObjectiveServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(ObjectiveServiceApplication.class, args);
    }
}
