package com.epm.interview.repository;

import com.epm.interview.entity.TemplateQuestion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface TemplateQuestionRepository extends JpaRepository<TemplateQuestion, UUID> {
    List<TemplateQuestion> findBySectionIdOrderByQuestionOrderAsc(UUID sectionId);
}
