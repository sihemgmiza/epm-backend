package com.epm.mobility.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InterviewFeedbackRequest {
    private Integer rating;
    private String feedback;
    private Boolean recommend;
}
