package com.epm.common.entity;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "competency", indexes = {
    @Index(name = "idx_competency_domain", columnList = "domain_id"),
    @Index(name = "idx_competency_status", columnList = "status"),
    @Index(name = "idx_competency_critical", columnList = "is_critical")
})
@Getter @Setter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class Competency extends BaseEntity {

    @Column(nullable = false, unique = true, length = 30)
    private String code;

    @Column(nullable = false, length = 200)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "domain_id", nullable = false)
    private CompetencyDomain domain;

    @Column(name = "is_critical")
    @Builder.Default
    private Boolean isCritical = false;

    @Column(name = "is_rare")
    @Builder.Default
    private Boolean isRare = false;

    @Column(name = "is_active")
    @Builder.Default
    private Boolean isActive = true;

    @Column(name = "max_level")
    @Builder.Default
    private Integer maxLevel = 5;

    @Column(name = "complexity_level")
    private Integer complexityLevel;

    @Builder.Default
    private Integer version = 1;

    @Column(length = 20)
    @Enumerated(EnumType.STRING)
    @Builder.Default
    private CompetencyStatus status = CompetencyStatus.ACTIVE;

    @Column(name = "effective_date")
    private LocalDate effectiveDate;

    @Column(name = "deprecated_date")
    private LocalDate deprecatedDate;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by")
    private Employee createdBy;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "updated_by")
    private Employee updatedBy;

    @OneToMany(mappedBy = "competency", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<CompetencyLevel> levels = new ArrayList<>();

    public enum CompetencyStatus {
        DRAFT, ACTIVE, DEPRECATED, ARCHIVED
    }

    // Convenience method - alias for domain
    public CompetencyDomain getCategory() {
        return domain;
    }
}
