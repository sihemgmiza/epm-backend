package com.epm.promotion.dto;

import lombok.*;
import java.util.UUID;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class VirtualSkillLevel {
    private UUID competencyId;
    private Integer level;
}
