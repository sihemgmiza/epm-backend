package com.epm.objective.entity;

import com.epm.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@Entity
@Table(name = "objective_templates", schema = "objectives")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ObjectiveTemplate extends BaseEntity {

    @Column(nullable = false)
    private String name;

    @Column(length = 2000)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ObjectiveCategory category;

    @Column(name = "default_weight")
    @Builder.Default
    private Integer defaultWeight = 20;

    @Column(name = "suggested_measure_type")
    @Enumerated(EnumType.STRING)
    private MeasureType suggestedMeasureType;

    @Column(name = "suggested_target_unit")
    private String suggestedTargetUnit;

    @Column(name = "smart_guidance", length = 2000)
    private String smartGuidance;

    @Column(name = "department_id")
    private UUID departmentId;

    @Column(name = "job_family_id")
    private UUID jobFamilyId;

    @Column(name = "is_active")
    @Builder.Default
    private Boolean isActive = true;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "key_result_suggestions", columnDefinition = "jsonb")
    private List<Map<String, Object>> keyResultSuggestions;
}
