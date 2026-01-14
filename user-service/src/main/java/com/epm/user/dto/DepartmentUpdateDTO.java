package com.epm.user.dto;

import jakarta.validation.constraints.Size;
import lombok.*;

import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DepartmentUpdateDTO {
    @Size(max = 200, message = "Department name cannot exceed 200 characters")
    private String deptName;

    private UUID parentId;

    private UUID managerId;

    private Boolean isActive;
}
