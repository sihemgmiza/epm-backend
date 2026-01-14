package com.epm.competency.entity;

import com.epm.common.entity.BaseEntity;
import com.epm.common.entity.Competency;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "activity_type_mapping")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class ActivityTypeMapping extends BaseEntity {

    @Column(name = "activity_type", nullable = false)
    private String activityType;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "competency_id", nullable = false)
    private Competency competency;

    @Column(name = "weight")
    private Integer weight;

    @Column(name = "is_active")
    private Boolean isActive = true;

    @Column(name = "description")
    private String description;
}
