package com.epm.talent.dto;

import jakarta.validation.constraints.*;
import lombok.*;
import java.math.BigDecimal;
import java.util.*;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class ScoreInputDTO {
    @NotNull private String axisType;
    @NotNull @DecimalMin("0") @DecimalMax("100") private BigDecimal score;
    private Map<String, Object> criteriaScores;
    private String comments;
}
