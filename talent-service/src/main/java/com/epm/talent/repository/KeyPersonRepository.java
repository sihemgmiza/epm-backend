package com.epm.talent.repository;

import com.epm.talent.entity.KeyPerson;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.math.BigDecimal;
import java.util.*;

@Repository
public interface KeyPersonRepository extends JpaRepository<KeyPerson, UUID> {
    Optional<KeyPerson> findByEmployeeId(UUID employeeId);
    boolean existsByEmployeeId(UUID employeeId);
    List<KeyPerson> findByStatus(KeyPerson.KeyPersonStatus status);

    @Query("SELECT kp FROM KeyPerson kp WHERE kp.globalScore >= :minScore ORDER BY kp.globalScore DESC")
    List<KeyPerson> findByMinGlobalScore(@Param("minScore") BigDecimal minScore);

    @Query("SELECT kp FROM KeyPerson kp ORDER BY kp.globalScore DESC")
    Page<KeyPerson> findTopKeyPersons(Pageable pageable);

    @Query("SELECT kp.status, COUNT(kp) FROM KeyPerson kp GROUP BY kp.status")
    List<Object[]> countByStatus();

    @Query("SELECT kp.employee.department.name, COUNT(kp) FROM KeyPerson kp GROUP BY kp.employee.department.name")
    List<Object[]> countByDepartment();

    @Query("SELECT AVG(kp.globalScore) FROM KeyPerson kp WHERE kp.globalScore IS NOT NULL")
    BigDecimal findAverageGlobalScore();

    @Query("SELECT COUNT(kp) FROM KeyPerson kp WHERE kp.successionPlan IS NOT NULL")
    Long countWithSuccessionPlan();

    @Query("SELECT COUNT(kp) FROM KeyPerson kp WHERE kp.retentionPlan IS NOT NULL")
    Long countWithRetentionPlan();

    @Query("SELECT kp FROM KeyPerson kp LEFT JOIN FETCH kp.successionPlan WHERE kp.id = :id")
    Optional<KeyPerson> findByIdWithSuccessionPlan(@Param("id") UUID id);

    @Query("SELECT kp FROM KeyPerson kp LEFT JOIN FETCH kp.retentionPlan WHERE kp.id = :id")
    Optional<KeyPerson> findByIdWithRetentionPlan(@Param("id") UUID id);
}
