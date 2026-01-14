package com.epm.evaluation.repository;

import com.epm.evaluation.entity.IndividualEvaluation;
import com.epm.evaluation.enums.EvaluationStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface IndividualEvaluationRepository extends JpaRepository<IndividualEvaluation, UUID> {

    Optional<IndividualEvaluation> findByEvaluationCode(String evaluationCode);

    /**
     * RG-EMI-02: Une seule évaluation peut être en cours à la fois pour un collaborateur
     */
    @Query("SELECT e FROM IndividualEvaluation e WHERE e.employeeId = :employeeId " +
           "AND e.status NOT IN ('VALIDATED', 'CANCELLED')")
    Optional<IndividualEvaluation> findActiveEvaluationForEmployee(@Param("employeeId") UUID employeeId);

    Page<IndividualEvaluation> findByEmployeeId(UUID employeeId, Pageable pageable);

    Page<IndividualEvaluation> findByManagerId(UUID managerId, Pageable pageable);

    Page<IndividualEvaluation> findByStatus(EvaluationStatus status, Pageable pageable);

    Page<IndividualEvaluation> findByEmployeeIdAndStatus(UUID employeeId, EvaluationStatus status, Pageable pageable);

    Page<IndividualEvaluation> findByManagerIdAndStatus(UUID managerId, EvaluationStatus status, Pageable pageable);

    @Query("SELECT e FROM IndividualEvaluation e WHERE e.managerId = :managerId " +
           "AND e.status IN :statuses")
    Page<IndividualEvaluation> findByManagerAndStatuses(
        @Param("managerId") UUID managerId,
        @Param("statuses") List<EvaluationStatus> statuses,
        Pageable pageable);

    @Query("SELECT e FROM IndividualEvaluation e WHERE e.departmentId = :departmentId")
    Page<IndividualEvaluation> findByDepartment(@Param("departmentId") UUID departmentId, Pageable pageable);

    @Query("SELECT e FROM IndividualEvaluation e WHERE e.hasSignificantGap = true " +
           "AND e.status = 'COMPARISON'")
    List<IndividualEvaluation> findEvaluationsWithSignificantGaps();

    @Query("SELECT e FROM IndividualEvaluation e WHERE e.selfEvalDeadline < :now " +
           "AND e.status = 'SELF_EVAL_PENDING'")
    List<IndividualEvaluation> findOverdueSelfEvaluations(@Param("now") LocalDateTime now);

    @Query("SELECT e FROM IndividualEvaluation e WHERE e.mgrEvalDeadline < :now " +
           "AND e.status = 'MGR_EVAL_PENDING'")
    List<IndividualEvaluation> findOverdueManagerEvaluations(@Param("now") LocalDateTime now);

    @Query("SELECT COUNT(e) FROM IndividualEvaluation e WHERE e.status = :status")
    long countByStatus(@Param("status") EvaluationStatus status);

    @Query("SELECT e.status, COUNT(e) FROM IndividualEvaluation e " +
           "WHERE e.departmentId = :departmentId GROUP BY e.status")
    List<Object[]> countByStatusForDepartment(@Param("departmentId") UUID departmentId);

    @Query("SELECT e FROM IndividualEvaluation e WHERE e.employeeId = :employeeId " +
           "AND e.status = 'VALIDATED' ORDER BY e.validatedAt DESC")
    List<IndividualEvaluation> findValidatedEvaluationsForEmployee(@Param("employeeId") UUID employeeId);
}
