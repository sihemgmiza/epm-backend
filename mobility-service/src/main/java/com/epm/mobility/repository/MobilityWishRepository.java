package com.epm.mobility.repository;

import com.epm.mobility.entity.MobilityType;
import com.epm.mobility.entity.MobilityWish;
import com.epm.mobility.entity.TimeHorizon;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface MobilityWishRepository extends JpaRepository<MobilityWish, UUID> {

    List<MobilityWish> findByEmployeeId(UUID employeeId);

    List<MobilityWish> findByEmployeeIdAndIsActiveTrue(UUID employeeId);

    @Query("SELECT mw FROM MobilityWish mw WHERE mw.mobilityType = :type AND mw.isActive = true")
    List<MobilityWish> findActiveByType(@Param("type") MobilityType type);

    @Query("SELECT mw FROM MobilityWish mw WHERE mw.timeHorizon = :horizon AND mw.isActive = true")
    List<MobilityWish> findActiveByTimeHorizon(@Param("horizon") TimeHorizon horizon);

    @Query("SELECT mw FROM MobilityWish mw WHERE mw.sharedWithManager = false AND mw.isActive = true")
    List<MobilityWish> findActiveNotDiscussedWithManager();

    @Query("SELECT mw FROM MobilityWish mw WHERE mw.targetCareerLadderId = :ladderId AND mw.isActive = true")
    List<MobilityWish> findByTargetCareerLadder(@Param("ladderId") UUID ladderId);

    @Query("SELECT mw.mobilityType, COUNT(mw) FROM MobilityWish mw WHERE mw.isActive = true " +
           "GROUP BY mw.mobilityType")
    List<Object[]> countActiveByMobilityType();

    @Query("SELECT COUNT(mw) FROM MobilityWish mw WHERE mw.employeeId IN :employeeIds AND mw.isActive = true")
    Long countActiveWishesByEmployees(@Param("employeeIds") List<UUID> employeeIds);

    @Query("SELECT DISTINCT mw.employeeId FROM MobilityWish mw WHERE mw.isActive = true")
    List<UUID> findEmployeesWithActiveWishes();

    @Query("SELECT mw FROM MobilityWish mw WHERE mw.employeeId = :employeeId AND mw.isActive = true")
    Optional<MobilityWish> findActiveByEmployeeId(@Param("employeeId") UUID employeeId);

    @Query("SELECT mw FROM MobilityWish mw WHERE mw.isActive = true")
    List<MobilityWish> findAllActive();

    @Query("SELECT mw FROM MobilityWish mw WHERE mw.sharedWithManager = true AND mw.isActive = true")
    List<MobilityWish> findByManagerId(@Param("managerId") UUID managerId);
}
