package com.epm.talent.repository;

import com.epm.talent.entity.SuccessionPlan;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.*;

@Repository
public interface SuccessionPlanRepository extends JpaRepository<SuccessionPlan, UUID> {
    Optional<SuccessionPlan> findByKeyPersonId(UUID keyPersonId);
    List<SuccessionPlan> findByStatus(SuccessionPlan.PlanStatus status);

    @Query("SELECT sp FROM SuccessionPlan sp LEFT JOIN FETCH sp.candidates WHERE sp.id = :id")
    Optional<SuccessionPlan> findByIdWithCandidates(@Param("id") UUID id);

    @Query("SELECT COUNT(sp) FROM SuccessionPlan sp WHERE sp.status = 'ACTIVE'")
    Long countActive();
}
