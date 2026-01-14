package com.epm.production.entity;

import com.epm.production.enums.CrmaStatus;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Compte Rendu Mensuel d'Activité
 * Epic 18 - US-PM-001: Génération automatique du CRMA
 */
@Entity
@Table(name = "crma", schema = "production",
    indexes = {
        @Index(name = "idx_crma_period", columnList = "year, month"),
        @Index(name = "idx_crma_department", columnList = "department_id"),
        @Index(name = "idx_crma_status", columnList = "status")
    },
    uniqueConstraints = {
        @UniqueConstraint(name = "uk_crma_period_scope", columnNames = {"year", "month", "scope", "scope_id"})
    })
@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class Crma {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "crma_code", nullable = false, unique = true, length = 50)
    private String crmaCode;

    @Column(name = "year", nullable = false)
    private Integer year;

    @Column(name = "month", nullable = false)
    private Integer month;

    @Column(name = "period_start", nullable = false)
    private LocalDate periodStart;

    @Column(name = "period_end", nullable = false)
    private LocalDate periodEnd;

    @Column(name = "scope", nullable = false, length = 20)
    private String scope; // SITE, DEPARTMENT, SQUAD, INDIVIDUAL

    @Column(name = "scope_id")
    private UUID scopeId;

    @Column(name = "scope_name", length = 200)
    private String scopeName;

    @Column(name = "department_id")
    private UUID departmentId;

    @Column(name = "department_name", length = 100)
    private String departmentName;

    // Capacité
    @Column(name = "working_days", nullable = false)
    private Integer workingDays;

    @Column(name = "headcount", nullable = false)
    private Integer headcount;

    @Column(name = "headcount_etp", precision = 10, scale = 2)
    private BigDecimal headcountEtp;

    @Column(name = "gross_capacity_hours", precision = 12, scale = 2)
    private BigDecimal grossCapacityHours;

    @Column(name = "gross_capacity_days", precision = 10, scale = 2)
    private BigDecimal grossCapacityDays;

    // Déductions
    @Column(name = "absence_hours", precision = 10, scale = 2)
    private BigDecimal absenceHours;

    @Column(name = "holiday_hours", precision = 10, scale = 2)
    private BigDecimal holidayHours;

    @Column(name = "extra_working_hours", precision = 10, scale = 2)
    private BigDecimal extraWorkingHours;

    @Column(name = "net_capacity_hours", precision = 12, scale = 2)
    private BigDecimal netCapacityHours;

    // Heures travaillées par Stream Line
    @Column(name = "hours_product", precision = 10, scale = 2)
    private BigDecimal hoursProduct;

    @Column(name = "hours_client", precision = 10, scale = 2)
    private BigDecimal hoursClient;

    @Column(name = "hours_support", precision = 10, scale = 2)
    private BigDecimal hoursSupport;

    @Column(name = "hours_rd", precision = 10, scale = 2)
    private BigDecimal hoursRd;

    @Column(name = "hours_internal", precision = 10, scale = 2)
    private BigDecimal hoursInternal;

    @Column(name = "productive_hours", precision = 12, scale = 2)
    private BigDecimal productiveHours;

    @Column(name = "total_logged_hours", precision = 12, scale = 2)
    private BigDecimal totalLoggedHours;

    // KPIs
    @Column(name = "productivity_rate", precision = 5, scale = 2)
    private BigDecimal productivityRate;

    @Column(name = "occupation_rate", precision = 5, scale = 2)
    private BigDecimal occupationRate;

    @Column(name = "availability_rate", precision = 5, scale = 2)
    private BigDecimal availabilityRate;

    // Valorisation (confidentiel)
    @Column(name = "cost_direct_tnd", precision = 15, scale = 2)
    private BigDecimal costDirectTnd;

    @Column(name = "cost_total_usd", precision = 15, scale = 2)
    private BigDecimal costTotalUsd;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private CrmaStatus status;

    @Column(name = "generated_at")
    private LocalDateTime generatedAt;

    @Column(name = "generated_by")
    private UUID generatedBy;

    @Column(name = "validated_at")
    private LocalDateTime validatedAt;

    @Column(name = "validated_by")
    private UUID validatedBy;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "absence_breakdown", columnDefinition = "jsonb")
    private Map<String, BigDecimal> absenceBreakdown;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "stream_breakdown", columnDefinition = "jsonb")
    private Map<String, BigDecimal> streamBreakdown;

    @OneToMany(mappedBy = "crma", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<CrmaDetail> details = new ArrayList<>();

    @Version
    private Long version;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (status == null) status = CrmaStatus.DRAFT;
        if (crmaCode == null) {
            crmaCode = String.format("CRMA-%d%02d-%s", year, month, scope.substring(0, 3));
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public void calculateKpis() {
        if (netCapacityHours != null && netCapacityHours.compareTo(BigDecimal.ZERO) > 0) {
            if (productiveHours != null) {
                productivityRate = productiveHours.divide(netCapacityHours, 4, java.math.RoundingMode.HALF_UP)
                    .multiply(BigDecimal.valueOf(100));
            }
            if (totalLoggedHours != null) {
                occupationRate = totalLoggedHours.divide(netCapacityHours, 4, java.math.RoundingMode.HALF_UP)
                    .multiply(BigDecimal.valueOf(100));
            }
        }
        if (grossCapacityHours != null && grossCapacityHours.compareTo(BigDecimal.ZERO) > 0 && netCapacityHours != null) {
            availabilityRate = netCapacityHours.divide(grossCapacityHours, 4, java.math.RoundingMode.HALF_UP)
                .multiply(BigDecimal.valueOf(100));
        }
    }
}
