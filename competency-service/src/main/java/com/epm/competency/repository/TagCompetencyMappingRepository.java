package com.epm.competency.repository;

import com.epm.competency.entity.TagCompetencyMapping;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface TagCompetencyMappingRepository extends JpaRepository<TagCompetencyMapping, UUID> {
    Optional<TagCompetencyMapping> findByOdooTagId(Long odooTagId);
    List<TagCompetencyMapping> findByCompetencyId(UUID competencyId);

    @Query("SELECT m FROM TagCompetencyMapping m WHERE m.validatedBy IS NULL")
    List<TagCompetencyMapping> findUnvalidatedMappings();

    boolean existsByOdooTagId(Long odooTagId);

    boolean existsByOdooTagName(String odooTagName);

    Optional<TagCompetencyMapping> findByOdooTagName(String odooTagName);
}
