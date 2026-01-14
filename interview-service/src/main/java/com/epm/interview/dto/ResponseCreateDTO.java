package com.epm.interview.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ResponseCreateDTO {
    @NotNull
    private UUID questionId;

    @NotBlank
    private String respondentType;

    private String textResponse;
    private Integer numericResponse;
    private Map<String, Object> jsonResponse;
}
