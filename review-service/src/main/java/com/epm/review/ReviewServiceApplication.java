package com.epm.review;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication(scanBasePackages = {"com.epm.review", "com.epm.common"})
@EntityScan(basePackages = {"com.epm.review.entity", "com.epm.common.entity"})
@EnableJpaRepositories(basePackages = {"com.epm.review.repository"})
@EnableJpaAuditing
@EnableCaching
public class ReviewServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(ReviewServiceApplication.class, args);
    }
}
