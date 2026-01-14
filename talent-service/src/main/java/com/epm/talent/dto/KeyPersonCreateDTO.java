package com.epm.talent.dto;

import jakarta.validation.constraints.*;
import lombok.*;
import java.util.*;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class KeyPersonCreateDTO {
    @NotNull private UUID employeeId;
    private String justification;
}
