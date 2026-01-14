package com.epm.objective.repository;

import com.epm.objective.entity.ObjectiveProgress;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Repository
public interface ObjectiveProgressRepository extends JpaRepository<ObjectiveProgress, UUID> {

    List<ObjectiveProgress> findByObjectiveIdOrderByProgressDateDesc(UUID objectiveId);

    @Query("SELECT p FROM ObjectiveProgress p WHERE p.objective.id = :objId ORDER BY p.progressDate DESC")
    List<ObjectiveProgress> findRecentByObjective(@Param("objId") UUID objectiveId);

    @Query("SELECT p FROM ObjectiveProgress p WHERE p.objective.employeeId = :empId AND p.progressDate >= :since ORDER BY p.progressDate DESC")
    List<ObjectiveProgress> findRecentByEmployee(@Param("empId") UUID employeeId, @Param("since") LocalDate since);

    @Query("SELECT p FROM ObjectiveProgress p WHERE p.objective.cycle.id = :cycleId AND p.progressDate >= :since ORDER BY p.progressDate DESC")
    List<ObjectiveProgress> findRecentByCycle(@Param("cycleId") UUID cycleId, @Param("since") LocalDate since);

    @Query("SELECT p.progressDate, AVG(p.currentPercentage) FROM ObjectiveProgress p " +
           "WHERE p.objective.cycle.id = :cycleId GROUP BY p.progressDate ORDER BY p.progressDate")
    List<Object[]> getProgressTrendByCycle(@Param("cycleId") UUID cycleId);
}
