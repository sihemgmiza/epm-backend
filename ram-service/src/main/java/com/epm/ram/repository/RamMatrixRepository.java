package com.epm.ram.repository;

import com.epm.ram.entity.RamMatrix;
import com.epm.ram.entity.RamMatrixStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface RamMatrixRepository extends JpaRepository<RamMatrix, UUID> {

    Optional<RamMatrix> findByMatrixCode(String matrixCode);

    boolean existsByMatrixCode(String matrixCode);

    List<RamMatrix> findByStatusAndIsActiveTrue(RamMatrixStatus status);

    List<RamMatrix> findByIsActiveTrue();

    Page<RamMatrix> findByDepartmentId(UUID departmentId, Pageable pageable);

    Page<RamMatrix> findByOrganizationId(UUID organizationId, Pageable pageable);

    @Query("SELECT m FROM RamMatrix m WHERE m.isActive = true AND m.status = 'ACTIVE'")
    List<RamMatrix> findAllActiveMatrices();

    @Query("SELECT m FROM RamMatrix m WHERE m.reviewDate <= :date AND m.isActive = true")
    List<RamMatrix> findMatricesDueForReview(@Param("date") LocalDate date);

    @Query("SELECT m FROM RamMatrix m WHERE m.ownerId = :ownerId AND m.isActive = true")
    List<RamMatrix> findByOwner(@Param("ownerId") UUID ownerId);
}
