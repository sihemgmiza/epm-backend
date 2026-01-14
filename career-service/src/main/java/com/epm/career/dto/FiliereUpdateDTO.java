package com.epm.career.dto;

import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FiliereUpdateDTO {
    @Size(max = 200)
    private String name;
    private String description;
    private Boolean isActive;
    private Integer displayOrder;
    private String iconName;
    private String colorCode;
}
