package com.epm.profile.dto;

import jakarta.validation.constraints.*;
import lombok.*;

import java.time.LocalDate;
import java.util.*;

@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class EmployeeSkillUpdateDTO {
    @Min(value = 1, message = "Level must be between 1 and 5")
    @Max(value = 5, message = "Level must be between 1 and 5")
    private Integer declaredLevel;

    private Boolean isKeySkill;

    @Min(value = 0)
    private Integer yearsExperience;

    private LocalDate lastUsedDate;

    private List<Map<String, Object>> evidence;

    private String notes;
}
