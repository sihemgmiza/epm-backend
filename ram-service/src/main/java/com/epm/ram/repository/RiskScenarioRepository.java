package com.epm.ram.repository;

import com.epm.ram.entity.RiskScenario;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface RiskScenarioRepository extends JpaRepository<RiskScenario, UUID> {

    Optional<RiskScenario> findByScenarioCode(String scenarioCode);

    boolean existsByScenarioCode(String scenarioCode);

    List<RiskScenario> findByRamMatrixId(UUID ramMatrixId);

    @Query("SELECT rs FROM RiskScenario rs WHERE rs.ramMatrix.id = :matrixId AND rs.isBaseline = true")
    Optional<RiskScenario> findBaselineScenario(@Param("matrixId") UUID matrixId);

    @Query("SELECT rs FROM RiskScenario rs WHERE rs.ramMatrix.id = :matrixId AND rs.scenarioType = :type")
    List<RiskScenario> findByMatrixAndType(@Param("matrixId") UUID matrixId, @Param("type") String type);

    @Query("SELECT rs FROM RiskScenario rs WHERE rs.simulatedBy = :userId ORDER BY rs.simulatedAt DESC")
    List<RiskScenario> findBySimulatedBy(@Param("userId") UUID userId, Pageable pageable);
}
