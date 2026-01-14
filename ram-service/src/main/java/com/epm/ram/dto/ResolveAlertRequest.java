package com.epm.ram.dto;

import jakarta.validation.constraints.*;
import lombok.*;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class ResolveAlertRequest {
    @NotBlank(message = "Resolution notes required")
    private String resolutionNotes;
}
