package com.epm.profile.dto;

import jakarta.validation.constraints.*;
import lombok.*;

import java.time.LocalDate;
import java.util.UUID;

@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class WishCreateDTO {
    @NotNull(message = "Employee ID is required")
    private UUID employeeId;

    @NotBlank(message = "Wish type is required")
    private String wishType;

    @NotBlank(message = "Target value is required")
    private String targetValue;

    @NotNull(message = "Priority is required")
    @Min(1) @Max(5)
    private Integer priority;

    private String motivation;

    private LocalDate targetDate;
}
