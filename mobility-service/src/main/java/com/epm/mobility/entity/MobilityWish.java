package com.epm.mobility.entity;

import com.epm.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Entity
@Table(name = "mobility_wishes")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MobilityWish extends BaseEntity {

    @Column(name = "employee_id", nullable = false)
    private UUID employeeId;

    @Enumerated(EnumType.STRING)
    @Column(name = "mobility_type", nullable = false)
    private MobilityType mobilityType;

    @Enumerated(EnumType.STRING)
    @Column(name = "time_horizon", nullable = false)
    @Builder.Default
    private TimeHorizon timeHorizon = TimeHorizon.ONE_TO_TWO_YEARS;

    @Column(name = "is_active")
    @Builder.Default
    private Boolean isActive = true;

    @Column(name = "geographic_mobility")
    @Builder.Default
    private Boolean geographicMobility = false;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "preferred_locations", columnDefinition = "jsonb")
    private List<String> preferredLocations;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "excluded_locations", columnDefinition = "jsonb")
    private List<String> excludedLocations;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "preferred_job_families", columnDefinition = "jsonb")
    private List<UUID> preferredJobFamilies;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "preferred_departments", columnDefinition = "jsonb")
    private List<UUID> preferredDepartments;

    @Column(name = "target_career_ladder_id")
    private UUID targetCareerLadderId;

    @Column(name = "target_career_step_id")
    private UUID targetCareerStepId;

    @Column(name = "motivation", length = 2000)
    private String motivation;

    @Column(name = "shared_with_manager")
    @Builder.Default
    private Boolean sharedWithManager = false;

    @Column(name = "shared_date")
    private LocalDate sharedDate;

    @Column(name = "manager_comment", length = 1000)
    private String managerComment;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    private Map<String, Object> additionalPreferences;

    @Column(name = "geographic_preferences", length = 2000)
    private String geographicPreferences;

    @Column(name = "functional_preferences", length = 2000)
    private String functionalPreferences;

    @Column(name = "constraints", length = 2000)
    private String constraints;

    // Alias methods for field name compatibility
    public Boolean getManagerAware() {
        return sharedWithManager;
    }

    public void setManagerAware(Boolean managerAware) {
        this.sharedWithManager = managerAware;
    }

    public Boolean getActive() {
        return isActive;
    }

    public void setActive(Boolean active) {
        this.isActive = active;
    }

    // Custom builder extension for alias field names
    public static class MobilityWishBuilder {
        public MobilityWishBuilder managerAware(Boolean managerAware) {
            this.sharedWithManager$value = managerAware;
            this.sharedWithManager$set = true;
            return this;
        }

        public MobilityWishBuilder active(Boolean active) {
            this.isActive$value = active;
            this.isActive$set = true;
            return this;
        }
    }
}
