package com.epm.workflow.repository;

import com.epm.workflow.entity.WorkflowConfiguration;
import com.epm.workflow.enums.MatrixType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface WorkflowConfigurationRepository extends JpaRepository<WorkflowConfiguration, UUID> {

    @Query("SELECT c FROM WorkflowConfiguration c WHERE c.matrixType = :matrixType " +
           "AND c.active = true AND c.effectiveFrom <= :now " +
           "AND (c.effectiveTo IS NULL OR c.effectiveTo > :now) " +
           "ORDER BY c.configVersion DESC")
    Optional<WorkflowConfiguration> findActiveConfigForMatrixType(
        @Param("matrixType") MatrixType matrixType,
        @Param("now") LocalDateTime now);

    List<WorkflowConfiguration> findByMatrixTypeOrderByConfigVersionDesc(MatrixType matrixType);

    List<WorkflowConfiguration> findByActiveTrue();

    @Query("SELECT c FROM WorkflowConfiguration c WHERE c.matrixType = :matrixType AND c.configVersion = :version")
    Optional<WorkflowConfiguration> findByMatrixTypeAndVersion(
        @Param("matrixType") MatrixType matrixType,
        @Param("version") Integer version);

    @Query("SELECT MAX(c.configVersion) FROM WorkflowConfiguration c WHERE c.matrixType = :matrixType")
    Optional<Integer> findMaxVersionByMatrixType(@Param("matrixType") MatrixType matrixType);

    @Query("SELECT c FROM WorkflowConfiguration c WHERE c.departmentId = :departmentId AND c.active = true")
    List<WorkflowConfiguration> findActiveByDepartment(@Param("departmentId") UUID departmentId);
}
