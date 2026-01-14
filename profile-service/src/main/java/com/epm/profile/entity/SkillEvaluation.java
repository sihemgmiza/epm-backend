package com.epm.profile.entity;

import com.epm.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "skill_evaluation")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class SkillEvaluation extends BaseEntity {

    @Column(name = "employee_skill_id", nullable = false)
    private UUID employeeSkillId;

    @Column(name = "evaluator_id", nullable = false)
    private UUID evaluatorId;

    @Column(name = "evaluation_type", nullable = false)
    private String evaluationType;

    @Column(name = "level_before")
    private Integer levelBefore;

    @Column(name = "level_after", nullable = false)
    private Integer levelAfter;

    @Column(name = "evaluation_date", nullable = false)
    private LocalDate evaluationDate;

    @Column
    private String comment;

    @Column
    private String evidence;

    @Column(name = "interview_id")
    private UUID interviewId;
}
