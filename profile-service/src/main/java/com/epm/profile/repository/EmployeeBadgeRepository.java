package com.epm.profile.repository;

import com.epm.profile.entity.EmployeeBadge;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.*;

@Repository
public interface EmployeeBadgeRepository extends JpaRepository<EmployeeBadge, UUID> {

    List<EmployeeBadge> findByEmployeeId(UUID employeeId);

    List<EmployeeBadge> findByEmployeeIdAndIsActiveTrue(UUID employeeId);

    Optional<EmployeeBadge> findByEmployeeIdAndBadgeCode(UUID employeeId, String badgeCode);

    boolean existsByEmployeeIdAndBadgeCode(UUID employeeId, String badgeCode);

    @Query("SELECT b FROM EmployeeBadge b WHERE b.badgeType = :type AND b.isActive = true")
    List<EmployeeBadge> findByType(@Param("type") String type);

    @Query("SELECT b FROM EmployeeBadge b WHERE b.expiryDate IS NOT NULL AND b.expiryDate < :date AND b.isActive = true")
    List<EmployeeBadge> findExpiredBadges(@Param("date") LocalDate date);

    @Query("SELECT b FROM EmployeeBadge b WHERE b.expiryDate BETWEEN :start AND :end AND b.isActive = true")
    List<EmployeeBadge> findExpiringBadges(@Param("start") LocalDate start, @Param("end") LocalDate end);

    @Query("SELECT COUNT(b) FROM EmployeeBadge b WHERE b.employeeId = :employeeId AND b.isActive = true")
    int countActiveByEmployeeId(@Param("employeeId") UUID employeeId);

    @Query("SELECT b.badgeType, COUNT(b) FROM EmployeeBadge b WHERE b.employeeId = :employeeId AND b.isActive = true GROUP BY b.badgeType")
    List<Object[]> countByTypeForEmployee(@Param("employeeId") UUID employeeId);
}
