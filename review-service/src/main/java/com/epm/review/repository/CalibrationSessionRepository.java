package com.epm.review.repository;

import com.epm.review.entity.CalibrationSession;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.*;

@Repository
public interface CalibrationSessionRepository extends JpaRepository<CalibrationSession, UUID> {

    Optional<CalibrationSession> findBySessionCode(String sessionCode);

    List<CalibrationSession> findByCampaignId(UUID campaignId);

    @Query("SELECT s FROM CalibrationSession s WHERE s.campaign.id = :campaignId AND s.status = :status")
    List<CalibrationSession> findByCampaignIdAndStatus(@Param("campaignId") UUID campaignId,
                                                        @Param("status") CalibrationSession.SessionStatus status);

    @Query("SELECT s FROM CalibrationSession s WHERE s.facilitatorId = :facilitatorId " +
           "AND s.status IN ('SCHEDULED', 'IN_PROGRESS') ORDER BY s.scheduledDate ASC")
    List<CalibrationSession> findUpcomingByFacilitator(@Param("facilitatorId") UUID facilitatorId);

    @Query("SELECT s FROM CalibrationSession s WHERE s.departmentId = :departmentId " +
           "ORDER BY s.scheduledDate DESC")
    List<CalibrationSession> findByDepartmentId(@Param("departmentId") UUID departmentId);

    @Query("SELECT s FROM CalibrationSession s WHERE s.scheduledDate BETWEEN :start AND :end " +
           "ORDER BY s.scheduledDate ASC")
    List<CalibrationSession> findByDateRange(@Param("start") LocalDateTime start,
                                              @Param("end") LocalDateTime end);

    @Query("SELECT COUNT(s) FROM CalibrationSession s WHERE s.campaign.id = :campaignId AND s.status = :status")
    long countByCampaignIdAndStatus(@Param("campaignId") UUID campaignId,
                                     @Param("status") CalibrationSession.SessionStatus status);
}
