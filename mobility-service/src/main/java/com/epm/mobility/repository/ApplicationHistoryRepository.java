package com.epm.mobility.repository;

import com.epm.mobility.entity.ApplicationHistory;
import com.epm.mobility.entity.ApplicationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ApplicationHistoryRepository extends JpaRepository<ApplicationHistory, UUID> {

    List<ApplicationHistory> findByApplicationIdOrderByChangedAtDesc(UUID applicationId);

    @Query("SELECT ah FROM ApplicationHistory ah WHERE ah.application.id = :applicationId " +
           "AND ah.newStatus = :status ORDER BY ah.changedAt DESC")
    Optional<ApplicationHistory> findLastTransitionTo(
            @Param("applicationId") UUID applicationId,
            @Param("status") ApplicationStatus status);
}
