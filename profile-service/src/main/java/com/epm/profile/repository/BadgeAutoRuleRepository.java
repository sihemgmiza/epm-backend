package com.epm.profile.repository;

import com.epm.profile.entity.BadgeAutoRule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.*;

@Repository
public interface BadgeAutoRuleRepository extends JpaRepository<BadgeAutoRule, UUID> {

    Optional<BadgeAutoRule> findByBadgeCode(String badgeCode);

    List<BadgeAutoRule> findByIsActiveTrue();

    @Query("SELECT r FROM BadgeAutoRule r WHERE r.badgeType = :type AND r.isActive = true")
    List<BadgeAutoRule> findActiveByType(@Param("type") String type);
}
