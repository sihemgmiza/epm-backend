package com.epm.competency.repository;

import com.epm.competency.entity.ActivityTypeMapping;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface ActivityTypeMappingRepository extends JpaRepository<ActivityTypeMapping, UUID> {

    List<ActivityTypeMapping> findByActivityType(String activityType);

    List<ActivityTypeMapping> findByIsActiveTrue();

    @Query("SELECT m FROM ActivityTypeMapping m WHERE m.competency.id = :competencyId")
    List<ActivityTypeMapping> findByCompetencyId(@Param("competencyId") UUID competencyId);
}
