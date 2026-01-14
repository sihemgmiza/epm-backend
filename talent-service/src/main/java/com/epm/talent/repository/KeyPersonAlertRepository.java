package com.epm.talent.repository;

import com.epm.talent.entity.KeyPersonAlert;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;
import java.util.*;

@Repository
public interface KeyPersonAlertRepository extends JpaRepository<KeyPersonAlert, UUID> {
    List<KeyPersonAlert> findByKeyPersonId(UUID keyPersonId);
    List<KeyPersonAlert> findByIsAcknowledgedFalseOrderBySeverityDescCreatedAtDesc();

    @Query("SELECT kpa FROM KeyPersonAlert kpa WHERE kpa.isAcknowledged = false ORDER BY kpa.createdAt DESC")
    Page<KeyPersonAlert> findActiveAlerts(Pageable pageable);
}
