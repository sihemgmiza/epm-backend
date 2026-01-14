package com.epm.pdi.repository;

import com.epm.pdi.entity.Training;
import com.epm.pdi.entity.TrainingType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface TrainingRepository extends JpaRepository<Training, UUID> {

    List<Training> findByIsActiveTrue();

    @Query("SELECT t FROM Training t WHERE t.isActive = true AND t.trainingType = :type")
    List<Training> findByTrainingTypeAndActive(@Param("type") TrainingType type);

    Page<Training> findByIsActiveTrue(Pageable pageable);

    @Query("SELECT t FROM Training t WHERE t.isActive = true AND (LOWER(t.title) LIKE LOWER(CONCAT('%', :keyword, '%')) OR LOWER(t.description) LIKE LOWER(CONCAT('%', :keyword, '%')))")
    List<Training> searchByKeyword(@Param("keyword") String keyword);
}
