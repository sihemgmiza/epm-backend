package com.epm.interview.repository;

import com.epm.interview.entity.InterviewResponse;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface InterviewResponseRepository extends JpaRepository<InterviewResponse, UUID> {
    List<InterviewResponse> findByInterviewId(UUID interviewId);
    List<InterviewResponse> findByInterviewIdAndRespondentType(UUID interviewId, InterviewResponse.RespondentType type);
    void deleteByInterviewId(UUID interviewId);
}
