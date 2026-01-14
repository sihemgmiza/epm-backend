package com.epm.ram;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication(scanBasePackages = {"com.epm.ram", "com.epm.common"})
@EntityScan(basePackages = {"com.epm.ram.entity", "com.epm.common.entity"})
@EnableJpaRepositories(basePackages = {"com.epm.ram.repository"})
@EnableCaching
@EnableScheduling
public class RamServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(RamServiceApplication.class, args);
    }
}
