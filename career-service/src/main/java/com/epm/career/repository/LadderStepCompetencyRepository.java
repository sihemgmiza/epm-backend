package com.epm.career.repository;

import com.epm.career.entity.LadderStepCompetency;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface LadderStepCompetencyRepository extends JpaRepository<LadderStepCompetency, UUID> {

    List<LadderStepCompetency> findByStepId(UUID stepId);

    void deleteByStepId(UUID stepId);

    @Query("SELECT lsc FROM LadderStepCompetency lsc WHERE lsc.step.id = :stepId AND lsc.isMandatory = true")
    List<LadderStepCompetency> findMandatoryByStepId(@Param("stepId") UUID stepId);
}
