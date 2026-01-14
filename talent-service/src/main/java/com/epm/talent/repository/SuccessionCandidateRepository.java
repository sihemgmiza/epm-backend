package com.epm.talent.repository;

import com.epm.talent.entity.SuccessionCandidate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.*;

@Repository
public interface SuccessionCandidateRepository extends JpaRepository<SuccessionCandidate, UUID> {
    List<SuccessionCandidate> findBySuccessionPlanIdOrderByPriorityRankAsc(UUID planId);
    List<SuccessionCandidate> findByCandidateId(UUID candidateId);
}
