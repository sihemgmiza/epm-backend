package com.epm.career.repository;

import com.epm.career.entity.CareerLadder;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface CareerLadderRepository extends JpaRepository<CareerLadder, UUID> {

    List<CareerLadder> findByFiliereIdAndIsActiveTrue(UUID filiereId);

    Optional<CareerLadder> findByCode(String code);

    boolean existsByCode(String code);

    @Query("SELECT l FROM CareerLadder l LEFT JOIN FETCH l.steps WHERE l.id = :id")
    Optional<CareerLadder> findByIdWithSteps(@Param("id") UUID id);

    @Query("SELECT l FROM CareerLadder l LEFT JOIN FETCH l.steps s LEFT JOIN FETCH s.requiredCompetencies WHERE l.id = :id")
    Optional<CareerLadder> findByIdWithStepsAndCompetencies(@Param("id") UUID id);

    @Query("SELECT COUNT(DISTINCT ecp.employee.id) FROM EmployeeCareerPosition ecp WHERE ecp.ladder.id = :ladderId")
    Long countEmployeesByLadderId(@Param("ladderId") UUID ladderId);
}
