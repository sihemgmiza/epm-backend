package com.epm.pdi.repository;

import com.epm.pdi.entity.DevelopmentObjective;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface DevelopmentObjectiveRepository extends JpaRepository<DevelopmentObjective, UUID> {

    List<DevelopmentObjective> findByPlanIdOrderBySortOrder(UUID planId);

    @Query("SELECT o FROM DevelopmentObjective o WHERE o.plan.id = :planId AND o.isAchieved = false")
    List<DevelopmentObjective> findPendingByPlanId(@Param("planId") UUID planId);
}
