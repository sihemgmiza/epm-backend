package com.epm.interview.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ResponseDTO {
    private UUID id;
    private UUID questionId;
    private String questionText;
    private String respondentType;
    private String textResponse;
    private Integer numericResponse;
    private Map<String, Object> jsonResponse;
    private LocalDateTime respondedAt;
}
