package com.epm.evaluation.dto;

import lombok.*;
import java.util.UUID;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class AlertsByDepartment {
    private UUID departmentId;
    private String departmentName;
    private long count;
}
