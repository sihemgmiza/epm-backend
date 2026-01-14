package com.epm.mobility;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication(scanBasePackages = {"com.epm.mobility", "com.epm.common"})
@EntityScan(basePackages = {"com.epm.mobility.entity", "com.epm.common.entity"})
@EnableJpaRepositories(basePackages = {"com.epm.mobility.repository"})
@EnableCaching
@EnableScheduling
public class MobilityServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(MobilityServiceApplication.class, args);
    }
}
