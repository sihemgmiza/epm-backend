package com.epm.interview.entity;

import com.epm.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;
import java.util.Map;

@Entity
@Table(name = "interview_response", indexes = {
    @Index(name = "idx_response_interview", columnList = "interview_id"),
    @Index(name = "idx_response_question", columnList = "question_id")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InterviewResponse extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "interview_id", nullable = false)
    private Interview interview;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "question_id", nullable = false)
    private TemplateQuestion question;

    @Enumerated(EnumType.STRING)
    @Column(name = "respondent_type", nullable = false, length = 20)
    private RespondentType respondentType;

    @Column(name = "text_response", columnDefinition = "TEXT")
    private String textResponse;

    @Column(name = "numeric_response")
    private Integer numericResponse;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "json_response", columnDefinition = "jsonb")
    private Map<String, Object> jsonResponse;

    @Column(name = "responded_at")
    private LocalDateTime respondedAt;

    public enum RespondentType {
        EMPLOYEE, MANAGER, HR
    }
}
