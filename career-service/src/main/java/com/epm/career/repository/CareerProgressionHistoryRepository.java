package com.epm.career.repository;

import com.epm.career.entity.CareerProgressionHistory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Repository
public interface CareerProgressionHistoryRepository extends JpaRepository<CareerProgressionHistory, UUID> {

    List<CareerProgressionHistory> findByEmployeeIdOrderByProgressionDateDesc(UUID employeeId);

    Page<CareerProgressionHistory> findByEmployeeId(UUID employeeId, Pageable pageable);

    @Query("SELECT cph FROM CareerProgressionHistory cph ORDER BY cph.progressionDate DESC")
    Page<CareerProgressionHistory> findRecentProgressions(Pageable pageable);

    @Query("SELECT cph FROM CareerProgressionHistory cph WHERE cph.progressionDate BETWEEN :startDate AND :endDate ORDER BY cph.progressionDate DESC")
    List<CareerProgressionHistory> findByDateRange(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);

    @Query("SELECT cph.progressionType, COUNT(cph) FROM CareerProgressionHistory cph " +
           "WHERE cph.progressionDate >= :since GROUP BY cph.progressionType")
    List<Object[]> countByTypesSince(@Param("since") LocalDate since);
}
