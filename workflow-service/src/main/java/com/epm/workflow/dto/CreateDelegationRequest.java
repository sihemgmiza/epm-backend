package com.epm.workflow.dto;

import com.epm.workflow.enums.MatrixType;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import java.time.LocalDateTime;
import java.util.UUID;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class CreateDelegationRequest {
    @NotNull(message = "Delegate ID is required")
    private UUID delegateId;

    @NotNull(message = "Start date is required")
    private LocalDateTime startDate;

    @NotNull(message = "End date is required")
    private LocalDateTime endDate;

    private MatrixType matrixType;

    private UUID departmentId;

    private String reason;
}
