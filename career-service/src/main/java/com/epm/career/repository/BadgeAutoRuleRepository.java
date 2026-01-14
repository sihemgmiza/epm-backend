package com.epm.career.repository;

import com.epm.career.entity.BadgeAutoRule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface BadgeAutoRuleRepository extends JpaRepository<BadgeAutoRule, UUID> {

    List<BadgeAutoRule> findByIsActiveTrueOrderByPriorityDesc();

    Optional<BadgeAutoRule> findByBadgeCode(String badgeCode);

    List<BadgeAutoRule> findByRuleType(BadgeAutoRule.RuleType ruleType);
}
