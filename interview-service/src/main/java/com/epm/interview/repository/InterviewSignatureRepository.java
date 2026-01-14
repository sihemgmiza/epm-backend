package com.epm.interview.repository;

import com.epm.interview.entity.InterviewSignature;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface InterviewSignatureRepository extends JpaRepository<InterviewSignature, UUID> {
    List<InterviewSignature> findByInterviewId(UUID interviewId);
    boolean existsByInterviewIdAndSignerRole(UUID interviewId, InterviewSignature.SignerRole role);
}
