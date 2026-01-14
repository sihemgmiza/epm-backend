package com.epm.review.repository;

import com.epm.review.entity.AssessmentCriteria;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface AssessmentCriteriaRepository extends JpaRepository<AssessmentCriteria, UUID> {

    List<AssessmentCriteria> findByAssessmentId(UUID assessmentId);

    void deleteByAssessmentId(UUID assessmentId);
}
