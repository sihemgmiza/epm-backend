package com.epm.profile.repository;

import com.epm.profile.entity.SkillEvaluation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.*;

@Repository
public interface SkillEvaluationRepository extends JpaRepository<SkillEvaluation, UUID> {

    List<SkillEvaluation> findByEmployeeSkillId(UUID employeeSkillId);

    List<SkillEvaluation> findByEmployeeSkillIdOrderByEvaluationDateDesc(UUID employeeSkillId);

    @Query("SELECT se FROM SkillEvaluation se WHERE se.evaluatorId = :evaluatorId ORDER BY se.evaluationDate DESC")
    List<SkillEvaluation> findByEvaluatorId(@Param("evaluatorId") UUID evaluatorId);

    @Query("SELECT se FROM SkillEvaluation se WHERE se.employeeSkillId = :skillId ORDER BY se.evaluationDate DESC LIMIT 1")
    Optional<SkillEvaluation> findLatestEvaluationBySkillId(@Param("skillId") UUID skillId);

    @Query("SELECT AVG(se.levelAfter) FROM SkillEvaluation se WHERE se.employeeSkillId = :skillId")
    BigDecimal avgEvaluatedLevelBySkillId(@Param("skillId") UUID skillId);
}
