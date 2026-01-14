package com.epm.mobility.repository;

import com.epm.mobility.entity.PostingCompetency;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface PostingCompetencyRepository extends JpaRepository<PostingCompetency, UUID> {

    List<PostingCompetency> findByPostingId(UUID postingId);

    List<PostingCompetency> findByPostingIdAndIsMandatoryTrue(UUID postingId);

    @Query("SELECT pc FROM PostingCompetency pc WHERE pc.competencyId = :competencyId")
    List<PostingCompetency> findByCompetencyId(@Param("competencyId") UUID competencyId);

    void deleteByPostingId(UUID postingId);

    @Query("SELECT DISTINCT pc.competencyId FROM PostingCompetency pc " +
           "JOIN pc.posting jp " +
           "WHERE jp.status = 'PUBLISHED'")
    List<UUID> findCompetenciesInDemand();
}
