package com.epm.competency.repository;

import com.epm.common.entity.CompetencyDomain;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface CompetencyDomainRepository extends JpaRepository<CompetencyDomain, UUID> {
    Optional<CompetencyDomain> findByCode(String code);
    List<CompetencyDomain> findByCategoryId(UUID categoryId);
    List<CompetencyDomain> findByCategoryIdOrderByDisplayOrderAsc(UUID categoryId);
    boolean existsByCode(String code);

    @Query("SELECT d FROM CompetencyDomain d WHERE d.parent.id = :parentId")
    List<CompetencyDomain> findByParentDomainId(@Param("parentId") UUID parentId);
}
