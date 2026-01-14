package com.epm.pdi.repository;

import com.epm.pdi.entity.TrainingRegistration;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface TrainingRegistrationRepository extends JpaRepository<TrainingRegistration, UUID> {

    List<TrainingRegistration> findBySessionId(UUID sessionId);

    List<TrainingRegistration> findByEmployeeIdOrderByRegisteredAtDesc(UUID employeeId);

    @Query("SELECT r FROM TrainingRegistration r WHERE r.employeeId = :employeeId AND r.session.startDate >= :date AND r.status IN ('APPROVED', 'CONFIRMED')")
    List<TrainingRegistration> findUpcomingByEmployeeId(@Param("employeeId") UUID employeeId, @Param("date") LocalDate date);

    Optional<TrainingRegistration> findBySessionIdAndEmployeeId(UUID sessionId, UUID employeeId);

    @Query("SELECT r FROM TrainingRegistration r WHERE r.status = 'PENDING' AND r.session.training.id IN (SELECT a.trainingId FROM DevelopmentAction a WHERE a.plan.managerId = :managerId)")
    List<TrainingRegistration> findPendingApprovalByManager(@Param("managerId") UUID managerId);

    @Query("SELECT COUNT(r) FROM TrainingRegistration r WHERE r.session.id = :sessionId AND r.status IN ('APPROVED', 'CONFIRMED', 'ATTENDED', 'COMPLETED')")
    long countActiveBySessionId(@Param("sessionId") UUID sessionId);
}
