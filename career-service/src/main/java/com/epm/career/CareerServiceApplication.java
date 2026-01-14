package com.epm.career;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication(scanBasePackages = {"com.epm.career", "com.epm.common"})
@EntityScan(basePackages = {"com.epm.career.entity", "com.epm.common.entity"})
@EnableJpaRepositories(basePackages = {"com.epm.career.repository"})
@EnableCaching
@EnableJpaAuditing
public class CareerServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(CareerServiceApplication.class, args);
    }
}
