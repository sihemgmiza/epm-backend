package com.epm.interview.repository;

import com.epm.interview.entity.InterviewCampaign;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Repository
public interface InterviewCampaignRepository extends JpaRepository<InterviewCampaign, UUID> {
    List<InterviewCampaign> findByStatus(InterviewCampaign.CampaignStatus status);

    @Query("SELECT c FROM InterviewCampaign c WHERE c.status = 'ACTIVE' AND c.endDate >= :today ORDER BY c.endDate ASC")
    List<InterviewCampaign> findActiveCampaigns(@Param("today") LocalDate today);

    @Query("SELECT c FROM InterviewCampaign c WHERE c.startDate <= :today AND c.endDate >= :today AND c.status = 'SCHEDULED'")
    List<InterviewCampaign> findCampaignsToActivate(@Param("today") LocalDate today);

    @Query("SELECT COUNT(c) FROM InterviewCampaign c WHERE c.status = 'ACTIVE'")
    Long countActiveCampaigns();
}
