package com.epm.workflow;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * EPM Workflow Service - Epic 15
 * Port: 8088
 */
@SpringBootApplication(scanBasePackages = {"com.epm.workflow", "com.epm.common"})
@EntityScan(basePackages = {"com.epm.workflow.entity", "com.epm.common.entity"})
@EnableJpaRepositories(basePackages = {"com.epm.workflow.repository"})
@EnableJpaAuditing
@EnableAsync
@EnableScheduling
public class WorkflowServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(WorkflowServiceApplication.class, args);
    }
}
