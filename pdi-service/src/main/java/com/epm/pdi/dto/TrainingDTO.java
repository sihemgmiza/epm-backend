package com.epm.pdi.dto;

import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class TrainingDTO {
    private UUID id;
    private String title;
    private String description;
    private String trainingType;
    private String deliveryMode;
    private String providerName;
    private String providerUrl;
    private Integer durationHours;
    private Integer durationDays;
    private BigDecimal cost;
    private String currency;
    private Boolean isCertification;
    private String certificationName;
    private Integer certificationValidityMonths;
    private Boolean isActive;
    private Integer maxParticipants;
    private Integer minParticipants;
    private List<Map<String, Object>> competencyLinks;
    private List<String> prerequisites;
    private Integer upcomingSessionCount;
    private Map<String, Object> metadata;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
