package com.epm.review.repository;

import com.epm.review.entity.TalentPool;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.*;

@Repository
public interface TalentPoolRepository extends JpaRepository<TalentPool, UUID> {

    Optional<TalentPool> findByPoolCode(String poolCode);

    List<TalentPool> findByPoolType(TalentPool.PoolType poolType);

    List<TalentPool> findByStatus(TalentPool.PoolStatus status);

    @Query("SELECT p FROM TalentPool p WHERE p.organizationId = :orgId AND p.status = 'ACTIVE'")
    List<TalentPool> findActiveByOrganization(@Param("orgId") UUID organizationId);

    @Query("SELECT p FROM TalentPool p WHERE p.ownerId = :ownerId")
    List<TalentPool> findByOwnerId(@Param("ownerId") UUID ownerId);

    @Query("SELECT p FROM TalentPool p WHERE p.currentSize < p.targetSize AND p.status = 'ACTIVE'")
    List<TalentPool> findPoolsBelowTarget();
}
