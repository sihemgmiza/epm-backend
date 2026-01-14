package com.epm.objective.repository;

import com.epm.objective.entity.KeyResultUpdate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Repository
public interface KeyResultUpdateRepository extends JpaRepository<KeyResultUpdate, UUID> {

    List<KeyResultUpdate> findByKeyResultIdOrderByUpdateDateDesc(UUID keyResultId);

    @Query("SELECT u FROM KeyResultUpdate u WHERE u.keyResult.objective.id = :objId ORDER BY u.updateDate DESC")
    List<KeyResultUpdate> findByObjective(@Param("objId") UUID objectiveId);

    @Query("SELECT u FROM KeyResultUpdate u WHERE u.keyResult.objective.employeeId = :empId AND u.updateDate >= :since ORDER BY u.updateDate DESC")
    List<KeyResultUpdate> findRecentByEmployee(@Param("empId") UUID employeeId, @Param("since") LocalDate since);
}
