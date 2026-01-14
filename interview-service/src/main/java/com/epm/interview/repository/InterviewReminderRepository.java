package com.epm.interview.repository;

import com.epm.interview.entity.InterviewReminder;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Repository
public interface InterviewReminderRepository extends JpaRepository<InterviewReminder, UUID> {
    List<InterviewReminder> findByIsSentFalseAndScheduledDateBefore(LocalDateTime date);
    List<InterviewReminder> findByInterviewId(UUID interviewId);
}
