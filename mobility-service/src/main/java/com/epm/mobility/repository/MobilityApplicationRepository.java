package com.epm.mobility.repository;

import com.epm.mobility.entity.ApplicationStatus;
import com.epm.mobility.entity.MobilityApplication;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

@Repository
public interface MobilityApplicationRepository extends JpaRepository<MobilityApplication, UUID> {

    Optional<MobilityApplication> findByApplicationCode(String applicationCode);

    List<MobilityApplication> findByEmployeeId(UUID employeeId);

    List<MobilityApplication> findByPostingId(UUID postingId);

    Page<MobilityApplication> findByPostingId(UUID postingId, Pageable pageable);

    List<MobilityApplication> findByPostingIdAndStatus(UUID postingId, ApplicationStatus status);

    @Query("SELECT ma FROM MobilityApplication ma WHERE ma.employeeId = :employeeId " +
           "AND ma.status NOT IN ('REJECTED', 'WITHDRAWN', 'CANCELLED')")
    List<MobilityApplication> findActiveApplicationsByEmployee(@Param("employeeId") UUID employeeId);

    @Query("SELECT ma FROM MobilityApplication ma WHERE ma.posting.hiringManagerId = :managerId " +
           "AND ma.status = :status")
    List<MobilityApplication> findByHiringManagerAndStatus(
            @Param("managerId") UUID managerId,
            @Param("status") ApplicationStatus status);

    @Query("SELECT ma FROM MobilityApplication ma WHERE ma.managerApprovalStatus = 'PENDING' " +
           "AND ma.status = 'MANAGER_APPROVAL'")
    List<MobilityApplication> findPendingManagerApprovals();

    @Query("SELECT ma FROM MobilityApplication ma WHERE ma.status = 'INTERVIEW_SCHEDULED' " +
           "AND ma.interviewDate BETWEEN :startDate AND :endDate")
    List<MobilityApplication> findUpcomingInterviews(
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate);

    @Query("SELECT COUNT(ma) FROM MobilityApplication ma WHERE ma.posting.id = :postingId")
    Long countByPosting(@Param("postingId") UUID postingId);

    @Query("SELECT COUNT(ma) FROM MobilityApplication ma WHERE ma.employeeId = :employeeId AND ma.status = :status")
    Long countByEmployeeAndStatus(@Param("employeeId") UUID employeeId, @Param("status") ApplicationStatus status);

    @Query("SELECT AVG(ma.overallMatchScore) FROM MobilityApplication ma WHERE ma.posting.id = :postingId")
    BigDecimal averageScoreByPosting(@Param("postingId") UUID postingId);

    @Query("SELECT ma FROM MobilityApplication ma WHERE ma.posting.id = :postingId " +
           "ORDER BY ma.overallMatchScore DESC")
    List<MobilityApplication> findByPostingOrderByScore(@Param("postingId") UUID postingId);

    @Query("SELECT ma.status, COUNT(ma) FROM MobilityApplication ma " +
           "WHERE ma.employeeId = :employeeId GROUP BY ma.status")
    List<Object[]> countByEmployeeGroupByStatus(@Param("employeeId") UUID employeeId);

    @Query("SELECT ma FROM MobilityApplication ma WHERE ma.employeeId = :employeeId " +
           "AND ma.posting.id = :postingId")
    Optional<MobilityApplication> findByEmployeeAndPosting(
            @Param("employeeId") UUID employeeId,
            @Param("postingId") UUID postingId);

    boolean existsByEmployeeIdAndPostingId(UUID employeeId, UUID postingId);

    List<MobilityApplication> findByPostingIdOrderByCompetencyMatchScoreDesc(UUID postingId);

    @Query("SELECT ma FROM MobilityApplication ma WHERE ma.currentManagerId = :managerId " +
           "AND ma.managerApprovalStatus = 'PENDING' AND ma.status = 'MANAGER_APPROVAL'")
    List<MobilityApplication> findPendingManagerApprovals(@Param("managerId") UUID managerId);

    @Query("SELECT MONTH(ma.createdAt), COUNT(ma) FROM MobilityApplication ma " +
           "WHERE ma.createdAt >= :startDate GROUP BY MONTH(ma.createdAt)")
    List<Object[]> countApplicationsByMonth(@Param("startDate") LocalDateTime startDate);
}
