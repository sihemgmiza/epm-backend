package com.epm.review.entity;

import com.epm.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDate;
import java.util.*;

@Entity
@Table(name = "talent_review_campaigns", schema = "review")
@Data @EqualsAndHashCode(callSuper = true)
@NoArgsConstructor @AllArgsConstructor @SuperBuilder
public class TalentReviewCampaign extends BaseEntity {

    @Column(name = "campaign_code", nullable = false, unique = true, length = 50)
    private String campaignCode;

    @Column(name = "name", nullable = false, length = 200)
    private String name;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "year", nullable = false)
    private Integer year;

    @Enumerated(EnumType.STRING)
    @Column(name = "period_type", nullable = false, length = 20)
    private PeriodType periodType;

    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;

    @Column(name = "end_date", nullable = false)
    private LocalDate endDate;

    @Column(name = "assessment_start_date")
    private LocalDate assessmentStartDate;

    @Column(name = "assessment_end_date")
    private LocalDate assessmentEndDate;

    @Column(name = "calibration_start_date")
    private LocalDate calibrationStartDate;

    @Column(name = "calibration_end_date")
    private LocalDate calibrationEndDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    @Builder.Default
    private CampaignStatus status = CampaignStatus.DRAFT;

    @Column(name = "organization_id")
    private UUID organizationId;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "included_departments", columnDefinition = "jsonb")
    private List<UUID> includedDepartments;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "excluded_employees", columnDefinition = "jsonb")
    private List<UUID> excludedEmployees;

    @Column(name = "min_tenure_months")
    @Builder.Default
    private Integer minTenureMonths = 6;

    @Column(name = "include_managers")
    @Builder.Default
    private Boolean includeManagers = true;

    @Column(name = "include_non_managers")
    @Builder.Default
    private Boolean includeNonManagers = true;

    @OneToMany(mappedBy = "campaign", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<TalentAssessment> assessments = new ArrayList<>();

    @OneToMany(mappedBy = "campaign", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<CalibrationSession> calibrationSessions = new ArrayList<>();

    public enum PeriodType {
        ANNUAL, SEMI_ANNUAL, QUARTERLY
    }

    public enum CampaignStatus {
        DRAFT, ASSESSMENT_OPEN, ASSESSMENT_CLOSED, CALIBRATION_IN_PROGRESS, COMPLETED, ARCHIVED
    }
}
