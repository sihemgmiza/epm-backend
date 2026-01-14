package com.epm.workflow.dto;

import com.epm.workflow.enums.MatrixType;
import lombok.*;
import java.time.LocalDateTime;
import java.util.UUID;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class DelegationResponse {
    private UUID id;
    private UUID delegatorId;
    private String delegatorName;
    private UUID delegateId;
    private String delegateName;
    private LocalDateTime startDate;
    private LocalDateTime endDate;
    private String scope;
    private MatrixType matrixType;
    private UUID departmentId;
    private String departmentName;
    private String reason;
    private boolean active;
    private boolean currentlyActive;
}
