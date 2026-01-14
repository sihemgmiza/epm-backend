package com.epm.pdi.repository;

import com.epm.pdi.entity.TrainingSession;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface TrainingSessionRepository extends JpaRepository<TrainingSession, UUID> {

    List<TrainingSession> findByTrainingIdOrderByStartDateDesc(UUID trainingId);

    @Query("SELECT s FROM TrainingSession s WHERE s.training.id = :trainingId AND s.startDate >= :date AND s.status IN ('PLANNED', 'OPEN_REGISTRATION')")
    List<TrainingSession> findUpcomingByTrainingId(@Param("trainingId") UUID trainingId, @Param("date") LocalDate date);

    @Query("SELECT s FROM TrainingSession s WHERE s.startDate >= :startDate AND s.startDate <= :endDate AND s.status IN ('PLANNED', 'OPEN_REGISTRATION')")
    List<TrainingSession> findUpcomingSessions(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);

    Optional<TrainingSession> findBySessionCode(String sessionCode);

    @Query("SELECT s FROM TrainingSession s WHERE s.status = 'OPEN_REGISTRATION' AND s.currentParticipants < s.maxParticipants")
    List<TrainingSession> findAvailableSessions();
}
