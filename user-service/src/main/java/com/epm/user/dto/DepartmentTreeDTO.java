package com.epm.user.dto;

import lombok.*;

import java.util.List;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DepartmentTreeDTO {
    private UUID id;
    private String deptCode;
    private String deptName;
    private EmployeeSummaryDTO manager;
    private Integer employeeCount;
    private List<DepartmentTreeDTO> children;
}
