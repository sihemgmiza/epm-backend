package com.epm.profile.entity;

import com.epm.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Entity
@Table(name = "employee_skill")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class EmployeeSkill extends BaseEntity {

    @Column(name = "employee_id", nullable = false)
    private UUID employeeId;

    @Column(name = "competency_id", nullable = false)
    private UUID competencyId;

    @Column(name = "declared_level")
    private Integer declaredLevel;

    @Column(name = "validated_level")
    private Integer validatedLevel;

    @Column(name = "effective_level")
    private Integer effectiveLevel;

    @Column(name = "target_level")
    private Integer targetLevel;

    @Column
    private Integer gap;

    @Column(name = "validated_by")
    private UUID validatedBy;

    @Column(name = "validated_at")
    private LocalDateTime validatedAt;

    @Column(name = "validation_comment")
    private String validationComment;

    @Column(name = "is_key_skill")
    @Builder.Default
    private Boolean isKeySkill = false;

    @Column(name = "years_experience")
    private Integer yearsExperience;

    @Column(name = "last_used_date")
    private LocalDate lastUsedDate;

    @Column(name = "evidence")
    @JdbcTypeCode(SqlTypes.JSON)
    private List<Map<String, Object>> evidence;

    @Column(name = "practice_score")
    private BigDecimal practiceScore;

    @Column(name = "last_evaluation_date")
    private LocalDate lastEvaluationDate;

    @Column(name = "last_practice_date")
    private LocalDate lastPracticeDate;

    @Column(name = "is_primary")
    private Boolean isPrimary = false;

    @Column(name = "interest_level")
    private Integer interestLevel;

    @Column
    private String notes;

    // Helper method for effective level calculation
    public Integer getEffectiveLevel() {
        if (effectiveLevel != null) return effectiveLevel;
        return validatedLevel != null ? validatedLevel : declaredLevel;
    }

    // Helper method for gap calculation
    public Integer getGap() {
        if (gap != null) return gap;
        if (declaredLevel != null && validatedLevel != null) {
            return declaredLevel - validatedLevel;
        }
        return null;
    }
}
