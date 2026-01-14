package com.epm.common.dto;

import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EmployeeDTO {
    private UUID id;
    private String employeeNumber;
    private String email;
    private String firstName;
    private String lastName;
    private String fullName;
    private String jobTitle;
    private UUID departmentId;
    private String departmentName;
    private UUID managerId;
    private String managerName;
    private LocalDate hireDate;
    private String employmentStatus;
    private String contractType;
    private String photoUrl;
    private String phone;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
