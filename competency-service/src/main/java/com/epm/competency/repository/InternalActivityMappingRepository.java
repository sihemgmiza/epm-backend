package com.epm.competency.repository;

import com.epm.competency.entity.InternalActivityMapping;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface InternalActivityMappingRepository extends JpaRepository<InternalActivityMapping, UUID> {
    List<InternalActivityMapping> findByIsActiveTrue();
    List<InternalActivityMapping> findByActivityType(String activityType);

    @Query("SELECT m FROM InternalActivityMapping m WHERE :taskName LIKE REPLACE(m.pattern, '%', '')")
    List<InternalActivityMapping> findMatchingPatterns(@Param("taskName") String taskName);
}
