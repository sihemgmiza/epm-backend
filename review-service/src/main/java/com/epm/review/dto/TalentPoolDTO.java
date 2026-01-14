package com.epm.review.dto;

import lombok.*;
import java.time.*;
import java.util.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TalentPoolDTO {
    private UUID id;
    private String poolCode;
    private String name;
    private String description;
    private String poolType;
    private Map<String, Object> eligibilityCriteria;
    private Integer targetSize;
    private Integer currentSize;
    private UUID organizationId;
    private UUID ownerId;
    private String ownerName;
    private String status;
    private List<TalentPoolMemberDTO> members;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
