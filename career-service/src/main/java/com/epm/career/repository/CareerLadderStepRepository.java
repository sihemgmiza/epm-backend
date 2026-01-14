package com.epm.career.repository;

import com.epm.career.entity.CareerLadderStep;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface CareerLadderStepRepository extends JpaRepository<CareerLadderStep, UUID> {

    List<CareerLadderStep> findByLadderIdOrderByStepOrderAsc(UUID ladderId);

    @Query("SELECT s FROM CareerLadderStep s LEFT JOIN FETCH s.requiredCompetencies WHERE s.id = :id")
    Optional<CareerLadderStep> findByIdWithCompetencies(@Param("id") UUID id);

    @Query("SELECT s FROM CareerLadderStep s WHERE s.ladder.id = :ladderId AND s.stepOrder > :currentOrder ORDER BY s.stepOrder ASC")
    List<CareerLadderStep> findNextSteps(@Param("ladderId") UUID ladderId, @Param("currentOrder") Integer currentOrder, Pageable pageable);

    @Query("SELECT s FROM CareerLadderStep s WHERE s.ladder.id = :ladderId AND s.isEntryPoint = true")
    List<CareerLadderStep> findEntryPoints(@Param("ladderId") UUID ladderId);

    @Query("SELECT COUNT(ecp) FROM EmployeeCareerPosition ecp WHERE ecp.currentStep.id = :stepId")
    Long countEmployeesByStepId(@Param("stepId") UUID stepId);
}
