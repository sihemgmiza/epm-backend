package com.epm.competency.repository;

import com.epm.common.entity.CompetencyLevel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface CompetencyLevelRepository extends JpaRepository<CompetencyLevel, UUID> {
    List<CompetencyLevel> findByCompetencyIdOrderByLevelAsc(UUID competencyId);
    Optional<CompetencyLevel> findByCompetencyIdAndLevel(UUID competencyId, Integer level);
}
