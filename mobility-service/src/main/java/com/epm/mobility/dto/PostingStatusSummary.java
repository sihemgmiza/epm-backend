package com.epm.mobility.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PostingStatusSummary {
    private Integer draft;
    private Integer published;
    private Integer closed;
    private Integer filled;
    private Integer cancelled;
}
