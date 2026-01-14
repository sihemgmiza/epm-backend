package com.epm.review.repository;

import com.epm.review.entity.TalentPoolMember;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.*;

@Repository
public interface TalentPoolMemberRepository extends JpaRepository<TalentPoolMember, UUID> {

    List<TalentPoolMember> findByPoolId(UUID poolId);

    List<TalentPoolMember> findByEmployeeId(UUID employeeId);

    @Query("SELECT m FROM TalentPoolMember m WHERE m.pool.id = :poolId AND m.status = 'ACTIVE'")
    List<TalentPoolMember> findActiveMembersByPool(@Param("poolId") UUID poolId);

    @Query("SELECT m FROM TalentPoolMember m WHERE m.employeeId = :employeeId AND m.status = 'ACTIVE'")
    List<TalentPoolMember> findActivePoolsByEmployee(@Param("employeeId") UUID employeeId);

    boolean existsByPoolIdAndEmployeeId(UUID poolId, UUID employeeId);

    @Query("SELECT COUNT(m) FROM TalentPoolMember m WHERE m.pool.id = :poolId AND m.status = 'ACTIVE'")
    long countActiveMembersByPool(@Param("poolId") UUID poolId);

    @Query("SELECT m FROM TalentPoolMember m WHERE m.addedBy = :addedBy ORDER BY m.addedDate DESC")
    List<TalentPoolMember> findByAddedBy(@Param("addedBy") UUID addedBy);
}
