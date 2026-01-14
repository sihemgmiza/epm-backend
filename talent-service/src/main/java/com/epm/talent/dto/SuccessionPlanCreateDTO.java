package com.epm.talent.dto;

import jakarta.validation.constraints.*;
import lombok.*;
import java.time.LocalDate;
import java.util.*;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class SuccessionPlanCreateDTO {
    @NotNull private UUID keyPersonId;
    private LocalDate targetDate;
    private UUID emergencySuccessorId;
    private UUID shortTermSuccessorId;
    private UUID longTermSuccessorId;
    private String notes;
}
