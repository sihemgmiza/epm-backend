package com.epm.competency.repository;

import com.epm.common.entity.Competency;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface CompetencyRepository extends JpaRepository<Competency, UUID>, JpaSpecificationExecutor<Competency> {
    Optional<Competency> findByCode(String code);
    List<Competency> findByDomainId(UUID domainId);
    List<Competency> findByDomainIdAndIsActiveTrue(UUID domainId);
    boolean existsByCode(String code);

    @Query("SELECT c FROM Competency c WHERE c.domain.category.id = :categoryId AND c.isActive = true")
    List<Competency> findActiveByCategoryId(@Param("categoryId") UUID categoryId);

    @Query("SELECT c FROM Competency c WHERE c.isCritical = true AND c.isActive = true")
    List<Competency> findCriticalCompetencies();

    @Query("SELECT c FROM Competency c WHERE LOWER(c.name) LIKE LOWER(CONCAT('%', :term, '%')) " +
           "OR LOWER(c.description) LIKE LOWER(CONCAT('%', :term, '%'))")
    Page<Competency> searchByTerm(@Param("term") String term, Pageable pageable);

    @Query(value = "SELECT c.* FROM competency c " +
           "WHERE to_tsvector('french', c.name || ' ' || COALESCE(c.description, '')) " +
           "@@ plainto_tsquery('french', :query)", nativeQuery = true)
    List<Competency> fullTextSearch(@Param("query") String query);
}
