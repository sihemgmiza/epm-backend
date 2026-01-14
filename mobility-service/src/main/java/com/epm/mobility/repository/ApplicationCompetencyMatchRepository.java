package com.epm.mobility.repository;

import com.epm.mobility.entity.ApplicationCompetencyMatch;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface ApplicationCompetencyMatchRepository extends JpaRepository<ApplicationCompetencyMatch, UUID> {

    List<ApplicationCompetencyMatch> findByApplicationId(UUID applicationId);

    @Query("SELECT acm FROM ApplicationCompetencyMatch acm WHERE acm.application.id = :applicationId " +
           "AND acm.gap > 0 ORDER BY acm.gap DESC")
    List<ApplicationCompetencyMatch> findGapsByApplication(@Param("applicationId") UUID applicationId);

    @Query("SELECT acm FROM ApplicationCompetencyMatch acm WHERE acm.application.id = :applicationId " +
           "AND acm.isMandatory = true AND acm.gap > 0")
    List<ApplicationCompetencyMatch> findMandatoryGaps(@Param("applicationId") UUID applicationId);

    void deleteByApplicationId(UUID applicationId);
}
