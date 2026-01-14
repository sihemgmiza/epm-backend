package com.epm.competency.repository;

import com.epm.competency.entity.TagCompetencyMapping;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface TagCompetencyMappingExtRepository extends JpaRepository<TagCompetencyMapping, UUID> {

    Optional<TagCompetencyMapping> findByOdooTagName(String tagName);

    boolean existsByOdooTagName(String tagName);

    @Query("SELECT m FROM TagCompetencyMapping m WHERE m.validatedAt IS NULL")
    List<TagCompetencyMapping> findUnvalidated();

    @Query("SELECT COUNT(m) FROM TagCompetencyMapping m WHERE m.isActive = true")
    long countActiveMappings();

    @Query(value = """
        SELECT m.* FROM tag_competency_mapping m
        WHERE m.is_active = true
        ORDER BY m.confidence_score DESC, m.created_at DESC
        """, nativeQuery = true)
    List<TagCompetencyMapping> findAllActiveOrdered();
}
