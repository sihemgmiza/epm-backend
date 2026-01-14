package com.epm.interview.entity;

import com.epm.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "interview_template")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InterviewTemplate extends BaseEntity {

    @Column(nullable = false, unique = true, length = 50)
    private String code;

    @Column(nullable = false, length = 200)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = "interview_type", nullable = false, length = 30)
    private InterviewType interviewType;

    @Column(name = "is_active")
    @Builder.Default
    private Boolean isActive = true;

    @Column(name = "version_number")
    @Builder.Default
    private Integer versionNumber = 1;

    @Column(name = "requires_manager_validation")
    @Builder.Default
    private Boolean requiresManagerValidation = true;

    @Column(name = "requires_hr_validation")
    @Builder.Default
    private Boolean requiresHrValidation = false;

    @OneToMany(mappedBy = "template", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("sectionOrder ASC")
    @Builder.Default
    private List<TemplateSection> sections = new ArrayList<>();

    public enum InterviewType {
        ANNUAL, PROBATION, PROFESSIONAL, RETURN_FROM_LEAVE, EXIT, CAREER_DEVELOPMENT, PERFORMANCE_REVIEW
    }
}
