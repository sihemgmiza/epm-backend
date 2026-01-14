package com.epm.mobility.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ApplicationStatusSummary {
    private Integer submitted;
    private Integer underReview;
    private Integer pendingManagerApproval;
    private Integer interviewScheduled;
    private Integer offerPending;
    private Integer accepted;
    private Integer rejected;
    private Integer withdrawn;
}
