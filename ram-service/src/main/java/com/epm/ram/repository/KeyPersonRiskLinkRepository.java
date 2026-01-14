package com.epm.ram.repository;

import com.epm.ram.entity.KeyPersonRiskLink;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface KeyPersonRiskLinkRepository extends JpaRepository<KeyPersonRiskLink, UUID> {

    List<KeyPersonRiskLink> findByCompetencyRiskId(UUID competencyRiskId);

    List<KeyPersonRiskLink> findByKeyPersonId(UUID keyPersonId);

    List<KeyPersonRiskLink> findByEmployeeId(UUID employeeId);

    Optional<KeyPersonRiskLink> findByCompetencyRiskIdAndKeyPersonId(UUID competencyRiskId, UUID keyPersonId);

    @Query("SELECT kprl FROM KeyPersonRiskLink kprl WHERE kprl.competencyRisk.ramMatrix.id = :matrixId")
    List<KeyPersonRiskLink> findByMatrix(@Param("matrixId") UUID matrixId);

    @Query("SELECT kprl FROM KeyPersonRiskLink kprl WHERE kprl.hasSuccessor = false " +
           "AND kprl.competencyRisk.riskLevel IN ('CRITICAL', 'HIGH')")
    List<KeyPersonRiskLink> findKeyPersonsWithoutSuccessors();

    @Query("SELECT COUNT(DISTINCT kprl.employeeId) FROM KeyPersonRiskLink kprl " +
           "WHERE kprl.competencyRisk.ramMatrix.id = :matrixId")
    Long countDistinctKeyPersonsByMatrix(@Param("matrixId") UUID matrixId);
}
