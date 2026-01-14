package com.epm.common.dto;

import lombok.*;

import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DepartmentDTO {
    private UUID id;
    private String code;
    private String name;
    private String description;
    private UUID parentId;
    private String parentName;
    private String path;
    private UUID managerId;
    private String managerName;
    private Integer employeeCount;
    private List<DepartmentDTO> children;
    private Boolean isActive;
}
