package com.epm.talent.repository;

import com.epm.talent.entity.RetentionPlan;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;
import java.util.*;

@Repository
public interface RetentionPlanRepository extends JpaRepository<RetentionPlan, UUID> {
    Optional<RetentionPlan> findByKeyPersonId(UUID keyPersonId);
    List<RetentionPlan> findByStatus(RetentionPlan.PlanStatus status);

    @Query("SELECT rp FROM RetentionPlan rp WHERE rp.flightRiskLevel = 'HIGH' OR rp.flightRiskScore >= 70")
    List<RetentionPlan> findHighFlightRisk();

    @Query("SELECT COUNT(rp) FROM RetentionPlan rp WHERE rp.flightRiskLevel = 'HIGH' OR rp.flightRiskScore >= 70")
    Long countHighFlightRisk();
}
