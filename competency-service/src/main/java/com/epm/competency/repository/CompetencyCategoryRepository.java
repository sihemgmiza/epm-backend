package com.epm.competency.repository;

import com.epm.common.entity.CompetencyCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface CompetencyCategoryRepository extends JpaRepository<CompetencyCategory, UUID> {
    Optional<CompetencyCategory> findByCode(String code);
    List<CompetencyCategory> findAllByOrderByDisplayOrderAsc();
    boolean existsByCode(String code);
}
