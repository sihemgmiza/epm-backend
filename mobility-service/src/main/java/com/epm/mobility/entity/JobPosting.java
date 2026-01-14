package com.epm.mobility.entity;

import com.epm.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Entity
@Table(name = "job_postings")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class JobPosting extends BaseEntity {

    @Column(name = "posting_code", nullable = false, unique = true)
    private String postingCode;

    @Column(nullable = false)
    private String title;

    @Column(length = 4000)
    private String description;

    @Column(name = "job_family_id")
    private UUID jobFamilyId;

    @Column(name = "career_ladder_id")
    private UUID careerLadderId;

    @Column(name = "career_step_id")
    private UUID careerStepId;

    @Column(name = "department_id", nullable = false)
    private UUID departmentId;

    @Column(name = "department_name")
    private String departmentName;

    @Column(name = "location_id")
    private UUID locationId;

    @Column(name = "location_name")
    private String locationName;

    @Column(name = "hiring_manager_id", nullable = false)
    private UUID hiringManagerId;

    @Enumerated(EnumType.STRING)
    @Column(name = "posting_type", nullable = false)
    @Builder.Default
    private PostingType postingType = PostingType.INTERNAL;

    @Enumerated(EnumType.STRING)
    @Column(name = "employment_type", nullable = false)
    @Builder.Default
    private EmploymentType employmentType = EmploymentType.FULL_TIME;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private PostingStatus status = PostingStatus.DRAFT;

    @Column(name = "publication_date")
    private LocalDate publicationDate;

    @Column(name = "closing_date")
    private LocalDate closingDate;

    @Column(name = "target_start_date")
    private LocalDate targetStartDate;

    @Column(name = "min_experience_years")
    private Integer minExperienceYears;

    @Column(name = "education_level")
    private String educationLevel;

    @Column(name = "is_remote_eligible")
    @Builder.Default
    private Boolean isRemoteEligible = false;

    @Column(name = "remote_percentage")
    private Integer remotePercentage;

    @Column(name = "salary_range_min")
    private BigDecimal salaryRangeMin;

    @Column(name = "salary_range_max")
    private BigDecimal salaryRangeMax;

    @Column(name = "currency")
    private String currency;

    @Column(name = "view_count")
    @Builder.Default
    private Integer viewCount = 0;

    @Column(name = "application_count_cached")
    @Builder.Default
    private Integer applicationCount = 0;

    @Column(name = "experience_required")
    private String experienceRequired;

    @Column(name = "education_required")
    private String educationRequired;

    @Column(name = "positions_available")
    @Builder.Default
    private Integer positionsAvailable = 1;

    @Column(name = "positions_filled")
    @Builder.Default
    private Integer positionsFilled = 0;

    @OneToMany(mappedBy = "posting", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<PostingCompetency> requiredCompetencies = new ArrayList<>();

    @OneToMany(mappedBy = "posting", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<MobilityApplication> applications = new ArrayList<>();

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "additional_requirements", columnDefinition = "jsonb")
    private List<String> additionalRequirements;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "benefits", columnDefinition = "jsonb")
    private List<String> benefits;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    private Map<String, Object> metadata;

    // Helper methods for field name aliases
    public Boolean getRemoteEligible() {
        return isRemoteEligible;
    }

    public void setRemoteEligible(Boolean remoteEligible) {
        this.isRemoteEligible = remoteEligible;
    }

    // Custom builder extension for remoteEligible alias
    public static class JobPostingBuilder {
        public JobPostingBuilder remoteEligible(Boolean remoteEligible) {
            this.isRemoteEligible$value = remoteEligible;
            this.isRemoteEligible$set = true;
            return this;
        }
    }
}
