package com.epm.evaluation.dto;

import jakarta.validation.constraints.NotNull;
import lombok.*;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class ResolveAlertRequest {
    @NotNull(message = "Resolution comment is required")
    private String comment;
}
