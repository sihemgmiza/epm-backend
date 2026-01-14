package com.epm.workflow.dto;

import com.epm.workflow.enums.MatrixType;
import jakarta.validation.constraints.*;
import lombok.*;
import java.util.Map;
import java.util.UUID;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class CreateWorkflowRequest {
    @NotNull(message = "Matrix type is required")
    private MatrixType matrixType;

    @NotBlank(message = "Entity type is required")
    private String entityType;

    @NotNull(message = "Entity ID is required")
    private UUID entityId;

    private UUID departmentId;

    private Map<String, Object> metadata;

    private UUID configurationId;
}
