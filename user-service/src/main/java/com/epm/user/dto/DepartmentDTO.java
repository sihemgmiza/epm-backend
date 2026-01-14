package com.epm.user.dto;

import lombok.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DepartmentDTO {
    private UUID id;
    private String deptCode;
    private String deptName;
    private DepartmentSummaryDTO parent;
    private EmployeeSummaryDTO manager;
    private Boolean isActive;
    private Integer employeeCount;
    private List<DepartmentSummaryDTO> children;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
