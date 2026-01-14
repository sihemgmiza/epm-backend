package com.epm.profile.dto;

import jakarta.validation.constraints.*;
import lombok.*;

import java.time.LocalDate;
import java.util.*;

@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class BadgeAwardDTO {
    @NotNull(message = "Employee ID is required")
    private UUID employeeId;

    @NotBlank(message = "Badge code is required")
    private String badgeCode;

    private LocalDate expiryDate;

    private Map<String, Object> metadata;
}
