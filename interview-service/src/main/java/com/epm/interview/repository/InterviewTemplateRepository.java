package com.epm.interview.repository;

import com.epm.interview.entity.InterviewTemplate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface InterviewTemplateRepository extends JpaRepository<InterviewTemplate, UUID> {
    Optional<InterviewTemplate> findByCode(String code);
    boolean existsByCode(String code);
    List<InterviewTemplate> findByIsActiveTrueOrderByNameAsc();
    List<InterviewTemplate> findByInterviewType(InterviewTemplate.InterviewType type);

    @Query("SELECT t FROM InterviewTemplate t LEFT JOIN FETCH t.sections s LEFT JOIN FETCH s.questions WHERE t.id = :id")
    Optional<InterviewTemplate> findByIdWithSectionsAndQuestions(@Param("id") UUID id);
}
