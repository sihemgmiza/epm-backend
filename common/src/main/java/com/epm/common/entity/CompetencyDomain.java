package com.epm.common.entity;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "competency_domain", indexes = {
    @Index(name = "idx_domain_category", columnList = "category_id")
})
@Getter @Setter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class CompetencyDomain extends BaseEntity {

    @Column(nullable = false, unique = true, length = 30)
    private String code;

    @Column(nullable = false, length = 150)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id", nullable = false)
    private CompetencyCategory category;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_id")
    private CompetencyDomain parent;

    // Alias for compatibility with services using parentDomain
    public CompetencyDomain getParentDomain() {
        return parent;
    }

    public void setParentDomain(CompetencyDomain parentDomain) {
        this.parent = parentDomain;
    }

    @Column(length = 1000)
    private String path;

    @Column(name = "display_order")
    @Builder.Default
    private Integer displayOrder = 0;

    @OneToMany(mappedBy = "domain", cascade = CascadeType.ALL)
    @Builder.Default
    private List<Competency> competencies = new ArrayList<>();
}
