package com.epm.pdi.repository;

import com.epm.pdi.entity.ActionProgress;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ActionProgressRepository extends JpaRepository<ActionProgress, UUID> {

    List<ActionProgress> findByActionIdOrderByProgressDateDesc(UUID actionId);

    @Query("SELECT ap FROM ActionProgress ap WHERE ap.action.id = :actionId ORDER BY ap.progressDate DESC LIMIT 1")
    Optional<ActionProgress> findLatestByActionId(@Param("actionId") UUID actionId);
}
