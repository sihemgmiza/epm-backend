package com.epm.objective.repository;

import com.epm.objective.entity.ObjectiveCompetencyLink;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface ObjectiveCompetencyLinkRepository extends JpaRepository<ObjectiveCompetencyLink, UUID> {

    List<ObjectiveCompetencyLink> findByObjectiveId(UUID objectiveId);

    List<ObjectiveCompetencyLink> findByCompetencyId(UUID competencyId);

    @Query("SELECT l FROM ObjectiveCompetencyLink l WHERE l.objective.employeeId = :empId")
    List<ObjectiveCompetencyLink> findByEmployee(@Param("empId") UUID employeeId);

    void deleteByObjectiveIdAndCompetencyIdNotIn(UUID objectiveId, List<UUID> competencyIds);
}
