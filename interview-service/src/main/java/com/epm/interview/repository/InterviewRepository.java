package com.epm.interview.repository;

import com.epm.interview.entity.Interview;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface InterviewRepository extends JpaRepository<Interview, UUID> {
    List<Interview> findByEmployeeId(UUID employeeId);
    List<Interview> findByManagerId(UUID managerId);
    List<Interview> findByCampaignId(UUID campaignId);

    @Query("SELECT i FROM Interview i WHERE i.status = :status")
    Page<Interview> findByStatus(@Param("status") Interview.InterviewStatus status, Pageable pageable);

    @Query("SELECT i FROM Interview i WHERE i.employee.id = :employeeId ORDER BY i.scheduledDate DESC")
    Page<Interview> findByEmployeeIdPaged(@Param("employeeId") UUID employeeId, Pageable pageable);

    @Query("SELECT i FROM Interview i WHERE i.manager.id = :managerId AND i.status IN ('SCHEDULED', 'PREPARATION', 'IN_PROGRESS', 'PENDING_VALIDATION')")
    List<Interview> findPendingByManager(@Param("managerId") UUID managerId);

    @Query("SELECT i FROM Interview i WHERE i.scheduledDate < :date AND i.status IN ('SCHEDULED', 'PREPARATION')")
    List<Interview> findOverdue(@Param("date") LocalDateTime date);

    @Query("SELECT COUNT(i) FROM Interview i WHERE i.campaign.id = :campaignId AND i.status = 'VALIDATED'")
    Long countCompletedByCampaign(@Param("campaignId") UUID campaignId);

    @Query("SELECT i.status, COUNT(i) FROM Interview i GROUP BY i.status")
    List<Object[]> countByStatus();

    @Query("SELECT i.template.interviewType, COUNT(i) FROM Interview i GROUP BY i.template.interviewType")
    List<Object[]> countByType();

    @Query("SELECT AVG(i.overallRating) FROM Interview i WHERE i.overallRating IS NOT NULL")
    Double findAverageRating();

    @Query("SELECT i FROM Interview i LEFT JOIN FETCH i.responses WHERE i.id = :id")
    Optional<Interview> findByIdWithResponses(@Param("id") UUID id);

    @Query("SELECT i FROM Interview i LEFT JOIN FETCH i.signatures WHERE i.id = :id")
    Optional<Interview> findByIdWithSignatures(@Param("id") UUID id);
}
