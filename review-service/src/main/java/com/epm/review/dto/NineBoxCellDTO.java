package com.epm.review.dto;

import lombok.*;
import java.util.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NineBoxCellDTO {
    private String position;
    private String displayName;
    private Integer count;
    private Double percentage;
    private List<NineBoxEmployeeDTO> employees;
}
