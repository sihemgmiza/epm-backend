package com.epm.review.repository;

import com.epm.review.entity.CalibrationChange;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.*;

@Repository
public interface CalibrationChangeRepository extends JpaRepository<CalibrationChange, UUID> {

    List<CalibrationChange> findBySessionId(UUID sessionId);

    List<CalibrationChange> findByAssessmentId(UUID assessmentId);

    @Query("SELECT c FROM CalibrationChange c WHERE c.employeeId = :employeeId ORDER BY c.changedAt DESC")
    List<CalibrationChange> findByEmployeeId(@Param("employeeId") UUID employeeId);

    @Query("SELECT COUNT(c) FROM CalibrationChange c WHERE c.session.id = :sessionId")
    long countBySessionId(@Param("sessionId") UUID sessionId);
}
