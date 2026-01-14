package com.epm.user.dto;

import jakarta.validation.constraints.*;
import lombok.*;

import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DepartmentCreateDTO {
    @NotBlank(message = "Department code is required")
    @Size(max = 20, message = "Department code cannot exceed 20 characters")
    private String deptCode;

    @NotBlank(message = "Department name is required")
    @Size(max = 200, message = "Department name cannot exceed 200 characters")
    private String deptName;

    private UUID parentId;

    private UUID managerId;
}
