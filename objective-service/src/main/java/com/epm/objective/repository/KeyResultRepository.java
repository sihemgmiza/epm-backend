package com.epm.objective.repository;

import com.epm.objective.entity.KeyResult;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface KeyResultRepository extends JpaRepository<KeyResult, UUID> {

    List<KeyResult> findByObjectiveIdOrderBySortOrder(UUID objectiveId);

    List<KeyResult> findByObjectiveId(UUID objectiveId);

    @Query("SELECT AVG(kr.progressPercentage) FROM KeyResult kr WHERE kr.objective.id = :objId")
    Double getAverageProgressByObjective(@Param("objId") UUID objectiveId);

    @Query("SELECT kr.status, COUNT(kr) FROM KeyResult kr WHERE kr.objective.id = :objId GROUP BY kr.status")
    List<Object[]> countByStatusAndObjective(@Param("objId") UUID objectiveId);

    @Query("SELECT COUNT(kr) FROM KeyResult kr WHERE kr.objective.cycle.id = :cycleId")
    int countByCycle(@Param("cycleId") UUID cycleId);

    @Query("SELECT AVG(kr.progressPercentage) FROM KeyResult kr WHERE kr.objective.cycle.id = :cycleId")
    Double getAverageProgressByCycle(@Param("cycleId") UUID cycleId);
}
