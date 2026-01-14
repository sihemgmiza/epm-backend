package com.epm.production.entity;

import com.epm.production.enums.StreamLine;
import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.util.UUID;

/**
 * Détail du CRMA par collaborateur
 * Epic 18 - US-PM-001
 */
@Entity
@Table(name = "crma_detail", schema = "production",
    indexes = {
        @Index(name = "idx_crma_detail_crma", columnList = "crma_id"),
        @Index(name = "idx_crma_detail_employee", columnList = "employee_id")
    })
@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class CrmaDetail {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "crma_id", nullable = false)
    private Crma crma;

    @Column(name = "employee_id", nullable = false)
    private UUID employeeId;

    @Column(name = "employee_name", length = 200)
    private String employeeName;

    @Column(name = "job_title", length = 100)
    private String jobTitle;

    @Column(name = "department_id")
    private UUID departmentId;

    @Column(name = "squad_id")
    private UUID squadId;

    @Column(name = "etp_ratio", precision = 5, scale = 2)
    private BigDecimal etpRatio;

    @Column(name = "gross_capacity", precision = 10, scale = 2)
    private BigDecimal grossCapacity;

    @Column(name = "absence_hours", precision = 10, scale = 2)
    private BigDecimal absenceHours;

    @Column(name = "net_capacity", precision = 10, scale = 2)
    private BigDecimal netCapacity;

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

    @Column(name = "productive_hours", precision = 10, scale = 2)
    private BigDecimal productiveHours;

    @Column(name = "total_logged", precision = 10, scale = 2)
    private BigDecimal totalLogged;

    @Column(name = "extra_working_hours", precision = 10, scale = 2)
    private BigDecimal extraWorkingHours;

    @Column(name = "productivity_rate", precision = 5, scale = 2)
    private BigDecimal productivityRate;

    @Column(name = "occupation_rate", precision = 5, scale = 2)
    private BigDecimal occupationRate;

    @Column(name = "hourly_rate_tnd", precision = 10, scale = 2)
    private BigDecimal hourlyRateTnd;

    @Column(name = "cost_tnd", precision = 12, scale = 2)
    private BigDecimal costTnd;

    @Version
    private Long version;

    public void calculateRates() {
        if (netCapacity != null && netCapacity.compareTo(BigDecimal.ZERO) > 0) {
            if (productiveHours != null) {
                productivityRate = productiveHours.divide(netCapacity, 4, java.math.RoundingMode.HALF_UP)
                    .multiply(BigDecimal.valueOf(100));
            }
            if (totalLogged != null) {
                occupationRate = totalLogged.divide(netCapacity, 4, java.math.RoundingMode.HALF_UP)
                    .multiply(BigDecimal.valueOf(100));
            }
        }
    }
}
