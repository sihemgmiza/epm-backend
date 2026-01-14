package com.epm.user.dto;

import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EmployeeDTO {
    private UUID id;
    private String employeeCode;
    private String firstName;
    private String lastName;
    private String fullName;
    private String email;
    private String jobTitle;
    private DepartmentSummaryDTO department;
    private EmployeeSummaryDTO manager;
    private LocalDateTime hireDate;
    private Boolean isActive;
    private Integer odooUserId;
    private Boolean hasSystemUser;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
