package com.epm.evaluation.dto;

import lombok.*;
import java.util.List;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class RadarChartData {
    private List<String> labels;
    private List<Integer> selfLevels;
    private List<Integer> managerLevels;
    private List<Integer> expectedLevels;
}
