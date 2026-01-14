package com.epm.pdi;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication(scanBasePackages = {"com.epm.pdi", "com.epm.common"})
@EntityScan(basePackages = {"com.epm.pdi.entity", "com.epm.common.entity"})
@EnableJpaRepositories(basePackages = {"com.epm.pdi.repository"})
@EnableCaching
@EnableScheduling
public class PdiServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(PdiServiceApplication.class, args);
    }
}
