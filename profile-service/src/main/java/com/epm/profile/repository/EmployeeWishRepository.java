package com.epm.profile.repository;

import com.epm.profile.entity.EmployeeWish;
import com.epm.profile.entity.WishType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.*;

@Repository
public interface EmployeeWishRepository extends JpaRepository<EmployeeWish, UUID> {

    List<EmployeeWish> findByEmployeeIdOrderByPriorityAsc(UUID employeeId);

    @Query("SELECT w FROM EmployeeWish w WHERE w.employeeId = :employeeId AND w.status = 'ACTIVE' ORDER BY w.priority")
    List<EmployeeWish> findActiveByEmployeeId(@Param("employeeId") UUID employeeId);

    @Query("SELECT w FROM EmployeeWish w WHERE w.wishType = :type AND w.status = 'ACTIVE'")
    List<EmployeeWish> findByWishType(@Param("type") WishType type);

    @Query("SELECT w FROM EmployeeWish w WHERE w.status = 'ACTIVE' AND w.reviewedBy IS NULL")
    List<EmployeeWish> findPendingReview();

    @Query("SELECT w FROM EmployeeWish w WHERE w.targetDate IS NOT NULL AND w.targetDate < :date AND w.status = 'ACTIVE'")
    List<EmployeeWish> findOverdueWishes(@Param("date") LocalDate date);

    @Query("SELECT w.wishType, COUNT(w) FROM EmployeeWish w WHERE w.status = 'ACTIVE' GROUP BY w.wishType")
    List<Object[]> countByWishType();

    @Query("SELECT COUNT(w) FROM EmployeeWish w WHERE w.employeeId = :employeeId AND w.status = 'ACTIVE'")
    int countActiveByEmployeeId(@Param("employeeId") UUID employeeId);
}
