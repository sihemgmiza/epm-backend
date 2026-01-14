package com.epm.review.repository;

import com.epm.review.entity.TalentAssessment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.*;

@Repository
public interface TalentAssessmentRepository extends JpaRepository<TalentAssessment, UUID> {

    Optional<TalentAssessment> findByCampaignIdAndEmployeeId(UUID campaignId, UUID employeeId);

    List<TalentAssessment> findByCampaignId(UUID campaignId);

    Page<TalentAssessment> findByCampaignId(UUID campaignId, Pageable pageable);

    List<TalentAssessment> findByEmployeeId(UUID employeeId);

    List<TalentAssessment> findByAssessorId(UUID assessorId);

    @Query("SELECT a FROM TalentAssessment a WHERE a.campaign.id = :campaignId AND a.status = :status")
    List<TalentAssessment> findByCampaignIdAndStatus(@Param("campaignId") UUID campaignId,
                                                      @Param("status") TalentAssessment.AssessmentStatus status);

    @Query("SELECT a FROM TalentAssessment a WHERE a.campaign.id = :campaignId AND a.nineBoxPosition = :position")
    List<TalentAssessment> findByCampaignIdAndNineBoxPosition(@Param("campaignId") UUID campaignId,
                                                               @Param("position") TalentAssessment.NineBoxPosition position);

    @Query("SELECT a FROM TalentAssessment a WHERE a.campaign.id = :campaignId AND a.retentionRisk IN :risks")
    List<TalentAssessment> findHighRetentionRisk(@Param("campaignId") UUID campaignId,
                                                  @Param("risks") List<TalentAssessment.RetentionRisk> risks);

    @Query("SELECT a FROM TalentAssessment a WHERE a.campaign.id = :campaignId " +
           "AND a.talentClassification IN ('TOP_TALENT', 'HIGH_POTENTIAL')")
    List<TalentAssessment> findTopTalent(@Param("campaignId") UUID campaignId);

    @Query("SELECT a FROM TalentAssessment a WHERE a.campaign.id = :campaignId " +
           "AND a.promotionReadiness = 'READY_NOW'")
    List<TalentAssessment> findReadyForPromotion(@Param("campaignId") UUID campaignId);

    @Query("SELECT a.nineBoxPosition, COUNT(a) FROM TalentAssessment a " +
           "WHERE a.campaign.id = :campaignId AND a.nineBoxPosition IS NOT NULL " +
           "GROUP BY a.nineBoxPosition")
    List<Object[]> countByNineBoxPosition(@Param("campaignId") UUID campaignId);

    @Query("SELECT a.talentClassification, COUNT(a) FROM TalentAssessment a " +
           "WHERE a.campaign.id = :campaignId AND a.talentClassification IS NOT NULL " +
           "GROUP BY a.talentClassification")
    List<Object[]> countByTalentClassification(@Param("campaignId") UUID campaignId);

    @Query("SELECT a.retentionRisk, COUNT(a) FROM TalentAssessment a " +
           "WHERE a.campaign.id = :campaignId AND a.retentionRisk IS NOT NULL " +
           "GROUP BY a.retentionRisk")
    List<Object[]> countByRetentionRisk(@Param("campaignId") UUID campaignId);

    @Query("SELECT a.promotionReadiness, COUNT(a) FROM TalentAssessment a " +
           "WHERE a.campaign.id = :campaignId AND a.promotionReadiness IS NOT NULL " +
           "GROUP BY a.promotionReadiness")
    List<Object[]> countByPromotionReadiness(@Param("campaignId") UUID campaignId);

    @Query("SELECT AVG(a.performanceScore) FROM TalentAssessment a WHERE a.campaign.id = :campaignId")
    Double averagePerformanceScore(@Param("campaignId") UUID campaignId);

    @Query("SELECT AVG(a.potentialScore) FROM TalentAssessment a WHERE a.campaign.id = :campaignId")
    Double averagePotentialScore(@Param("campaignId") UUID campaignId);

    @Query("SELECT a FROM TalentAssessment a WHERE a.assessorId = :managerId " +
           "AND a.campaign.status IN ('ASSESSMENT_OPEN', 'CALIBRATION_IN_PROGRESS') " +
           "ORDER BY a.createdAt DESC")
    List<TalentAssessment> findTeamAssessments(@Param("managerId") UUID managerId);

    @Query("SELECT a FROM TalentAssessment a WHERE a.campaign.id = :campaignId " +
           "AND a.calibrated = false AND a.status = 'SUBMITTED'")
    List<TalentAssessment> findPendingCalibration(@Param("campaignId") UUID campaignId);

    boolean existsByCampaignIdAndEmployeeId(UUID campaignId, UUID employeeId);
}
