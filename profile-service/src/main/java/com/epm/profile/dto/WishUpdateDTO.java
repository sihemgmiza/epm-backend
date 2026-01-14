package com.epm.profile.dto;

import jakarta.validation.constraints.*;
import lombok.*;

import java.time.LocalDate;

@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class WishUpdateDTO {
    private String targetValue;

    @Min(1) @Max(5)
    private Integer priority;

    private String motivation;

    private LocalDate targetDate;

    private String status;
}
