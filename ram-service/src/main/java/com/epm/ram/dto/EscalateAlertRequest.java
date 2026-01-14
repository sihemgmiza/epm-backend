package com.epm.ram.dto;

import jakarta.validation.constraints.*;
import lombok.*;

import java.util.UUID;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class EscalateAlertRequest {
    @NotNull(message = "Escalate to user ID required")
    private UUID escalateTo;

    private String reason;
}
