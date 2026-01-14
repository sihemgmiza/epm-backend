package com.epm.review.repository;

import com.epm.review.entity.TalentAssessment;
import com.epm.review.entity.TalentReviewCampaign;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.*;

@Repository
public interface TalentReviewCampaignRepository extends JpaRepository<TalentReviewCampaign, UUID> {

    Optional<TalentReviewCampaign> findByCampaignCode(String campaignCode);

    List<TalentReviewCampaign> findByYear(Integer year);

    List<TalentReviewCampaign> findByStatus(TalentReviewCampaign.CampaignStatus status);

    @Query("SELECT c FROM TalentReviewCampaign c WHERE c.status IN :statuses ORDER BY c.startDate DESC")
    List<TalentReviewCampaign> findByStatusIn(@Param("statuses") List<TalentReviewCampaign.CampaignStatus> statuses);

    @Query("SELECT c FROM TalentReviewCampaign c WHERE c.organizationId = :orgId ORDER BY c.year DESC, c.startDate DESC")
    List<TalentReviewCampaign> findByOrganizationId(@Param("orgId") UUID organizationId);

    @Query("SELECT c FROM TalentReviewCampaign c WHERE c.status = 'ASSESSMENT_OPEN' " +
           "AND c.assessmentEndDate >= :today")
    List<TalentReviewCampaign> findActiveCampaigns(@Param("today") LocalDate today);

    @Query("SELECT COUNT(a) FROM TalentAssessment a WHERE a.campaign.id = :campaignId")
    long countAssessmentsByCampaign(@Param("campaignId") UUID campaignId);

    @Query("SELECT COUNT(a) FROM TalentAssessment a WHERE a.campaign.id = :campaignId AND a.status = :status")
    long countAssessmentsByCampaignAndStatus(@Param("campaignId") UUID campaignId,
                                              @Param("status") TalentAssessment.AssessmentStatus status);
}
