package com.epm.pdi.entity;

import com.epm.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.util.*;

@Entity
@Table(name = "training_catalog")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Training extends BaseEntity {

    @Column(nullable = false)
    private String title;

    @Column(length = 2000)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = "training_type", nullable = false)
    private TrainingType trainingType;

    @Enumerated(EnumType.STRING)
    @Column(name = "delivery_mode", nullable = false)
    @Builder.Default
    private DeliveryMode deliveryMode = DeliveryMode.IN_PERSON;

    @Column(name = "provider_name")
    private String providerName;

    @Column(name = "provider_url")
    private String providerUrl;

    @Column(name = "duration_hours")
    private Integer durationHours;

    @Column(name = "duration_days")
    private Integer durationDays;

    @Column(precision = 15, scale = 2)
    private BigDecimal cost;

    @Column(length = 3)
    @Builder.Default
    private String currency = "EUR";

    @Column(name = "is_certification")
    @Builder.Default
    private Boolean isCertification = false;

    @Column(name = "certification_name")
    private String certificationName;

    @Column(name = "certification_validity_months")
    private Integer certificationValidityMonths;

    @Column(name = "is_active")
    @Builder.Default
    private Boolean isActive = true;

    @Column(name = "max_participants")
    private Integer maxParticipants;

    @Column(name = "min_participants")
    private Integer minParticipants;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "competency_links", columnDefinition = "jsonb")
    private List<Map<String, Object>> competencyLinks;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "prerequisites", columnDefinition = "jsonb")
    private List<String> prerequisites;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    private Map<String, Object> metadata;
}
