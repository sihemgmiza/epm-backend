package com.epm.review.repository;

import com.epm.review.entity.SuccessionCandidate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.*;

@Repository
public interface SuccessionCandidateRepository extends JpaRepository<SuccessionCandidate, UUID> {

    List<SuccessionCandidate> findByPlanId(UUID planId);

    @Query("SELECT c FROM SuccessionCandidate c WHERE c.plan.id = :planId AND c.status = 'ACTIVE' " +
           "ORDER BY c.readiness DESC, c.priority ASC")
    List<SuccessionCandidate> findActiveCandidatesByPlan(@Param("planId") UUID planId);

    @Query("SELECT c FROM SuccessionCandidate c WHERE c.candidateId = :candidateId AND c.status = 'ACTIVE'")
    List<SuccessionCandidate> findByCandidateId(@Param("candidateId") UUID candidateId);

    @Query("SELECT c FROM SuccessionCandidate c WHERE c.readiness = :readiness AND c.status = 'ACTIVE'")
    List<SuccessionCandidate> findByReadiness(@Param("readiness") SuccessionCandidate.Readiness readiness);

    @Query("SELECT c FROM SuccessionCandidate c WHERE c.mentorId = :mentorId AND c.status = 'ACTIVE'")
    List<SuccessionCandidate> findByMentorId(@Param("mentorId") UUID mentorId);

    boolean existsByPlanIdAndCandidateId(UUID planId, UUID candidateId);

    @Query("SELECT c.readiness, COUNT(c) FROM SuccessionCandidate c WHERE c.status = 'ACTIVE' GROUP BY c.readiness")
    List<Object[]> countByReadiness();
}
