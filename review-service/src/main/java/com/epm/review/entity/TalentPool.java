package com.epm.review.entity;

import com.epm.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.util.*;

@Entity
@Table(name = "talent_pools", schema = "review")
@Data @EqualsAndHashCode(callSuper = true)
@NoArgsConstructor @AllArgsConstructor @SuperBuilder
public class TalentPool extends BaseEntity {

    @Column(name = "pool_code", nullable = false, unique = true, length = 50)
    private String poolCode;

    @Column(name = "name", nullable = false, length = 200)
    private String name;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = "pool_type", nullable = false, length = 30)
    private PoolType poolType;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "eligibility_criteria", columnDefinition = "jsonb")
    private Map<String, Object> eligibilityCriteria;

    @Column(name = "target_size")
    private Integer targetSize;

    @Column(name = "current_size")
    @Builder.Default
    private Integer currentSize = 0;

    @Column(name = "organization_id")
    private UUID organizationId;

    @Column(name = "owner_id")
    private UUID ownerId;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    @Builder.Default
    private PoolStatus status = PoolStatus.ACTIVE;

    @OneToMany(mappedBy = "pool", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<TalentPoolMember> members = new ArrayList<>();

    public enum PoolType {
        HIGH_POTENTIAL, TOP_PERFORMER, LEADERSHIP_PIPELINE,
        TECHNICAL_EXPERTS, FUTURE_LEADERS, EMERGING_TALENT
    }

    public enum PoolStatus {
        ACTIVE, INACTIVE, ARCHIVED
    }
}
