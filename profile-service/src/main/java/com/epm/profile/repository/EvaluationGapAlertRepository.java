package com.epm.profile.repository;

import com.epm.profile.entity.EvaluationGapAlert;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.*;

@Repository
public interface EvaluationGapAlertRepository extends JpaRepository<EvaluationGapAlert, UUID> {

    List<EvaluationGapAlert> findByEmployeeSkillId(UUID employeeSkillId);

    @Query("SELECT a FROM EvaluationGapAlert a WHERE a.alertStatus = :status")
    List<EvaluationGapAlert> findByStatus(@Param("status") String status);

    @Query("SELECT a FROM EvaluationGapAlert a WHERE a.alertStatus = 'ACTIVE' ORDER BY a.gapValue DESC")
    List<EvaluationGapAlert> findActiveAlerts();

    @Query("SELECT COUNT(a) FROM EvaluationGapAlert a WHERE a.alertStatus = 'ACTIVE'")
    int countActiveAlerts();
}
