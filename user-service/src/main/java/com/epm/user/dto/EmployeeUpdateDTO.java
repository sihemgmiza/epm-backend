package com.epm.user.dto;

import jakarta.validation.constraints.*;
import lombok.*;

import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EmployeeUpdateDTO {
    @Size(max = 100, message = "First name cannot exceed 100 characters")
    private String firstName;

    @Size(max = 100, message = "Last name cannot exceed 100 characters")
    private String lastName;

    @Email(message = "Invalid email format")
    private String email;

    @Size(max = 200, message = "Job title cannot exceed 200 characters")
    private String jobTitle;

    private UUID departmentId;

    private UUID managerId;

    private Boolean isActive;

    private Integer odooUserId;
}
