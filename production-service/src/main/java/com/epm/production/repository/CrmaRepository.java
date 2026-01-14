package com.epm.production.repository;

import com.epm.production.entity.Crma;
import com.epm.production.enums.CrmaStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface CrmaRepository extends JpaRepository<Crma, UUID> {

    Optional<Crma> findByYearAndMonthAndScopeAndScopeId(
        Integer year, Integer month, String scope, UUID scopeId);

    Page<Crma> findByYearOrderByMonthDesc(Integer year, Pageable pageable);

    Page<Crma> findByDepartmentIdOrderByYearDescMonthDesc(UUID departmentId, Pageable pageable);

    @Query("SELECT c FROM Crma c WHERE c.year = :year AND c.month = :month AND c.scope = 'SITE'")
    Optional<Crma> findSiteCrma(@Param("year") Integer year, @Param("month") Integer month);

    @Query("SELECT c FROM Crma c WHERE c.status = :status ORDER BY c.year DESC, c.month DESC")
    Page<Crma> findByStatus(@Param("status") CrmaStatus status, Pageable pageable);

    @Query("SELECT c FROM Crma c WHERE c.year = :year AND c.scope = :scope ORDER BY c.month")
    List<Crma> findYearlyTrend(@Param("year") Integer year, @Param("scope") String scope);

    @Query("SELECT AVG(c.productivityRate) FROM Crma c WHERE c.year = :year AND c.scope = 'SITE'")
    Double getAverageProductivityForYear(@Param("year") Integer year);

    @Query("SELECT c FROM Crma c WHERE c.productivityRate < :threshold AND c.status = 'VALIDATED'")
    List<Crma> findLowProductivityCrmas(@Param("threshold") java.math.BigDecimal threshold);
}
