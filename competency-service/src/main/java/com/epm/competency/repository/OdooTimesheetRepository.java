package com.epm.competency.repository;

import com.epm.competency.entity.OdooTimesheet;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Repository
public interface OdooTimesheetRepository extends JpaRepository<OdooTimesheet, UUID> {
    List<OdooTimesheet> findByEmployeeIdAndDateBetween(UUID employeeId, LocalDate from, LocalDate to);
    List<OdooTimesheet> findByTagIdAndDateBetween(Long tagId, LocalDate from, LocalDate to);

    @Query("SELECT ot FROM OdooTimesheet ot WHERE ot.importBatchId = :batchId")
    List<OdooTimesheet> findByImportBatchId(@Param("batchId") UUID batchId);

    @Query("SELECT SUM(ot.hours) FROM OdooTimesheet ot WHERE ot.employee.id = :employeeId " +
           "AND ot.date >= :fromDate AND ot.tagId = :tagId")
    BigDecimal sumHoursByEmployeeAndTag(@Param("employeeId") UUID employeeId,
                                         @Param("tagId") Long tagId,
                                         @Param("fromDate") LocalDate fromDate);

    @Query("SELECT ot.employee.id, SUM(ot.hours) FROM OdooTimesheet ot " +
           "JOIN TagCompetencyMapping tcm ON tcm.odooTagId = ot.tagId " +
           "WHERE tcm.competency.id = :competencyId AND ot.date >= :fromDate " +
           "GROUP BY ot.employee.id")
    List<Object[]> sumHoursByCompetencyGroupByEmployee(@Param("competencyId") UUID competencyId,
                                                        @Param("fromDate") LocalDate fromDate);

    boolean existsByOdooId(Long odooId);

    @Query("SELECT tcm.competency.id, SUM(ot.hours), COUNT(DISTINCT ot.employee.id) " +
           "FROM OdooTimesheet ot " +
           "JOIN TagCompetencyMapping tcm ON ot.tagNames LIKE CONCAT('%', tcm.odooTagName, '%') " +
           "WHERE ot.date >= :fromDate " +
           "GROUP BY tcm.competency.id " +
           "ORDER BY SUM(ot.hours) DESC")
    List<Object[]> sumHoursByCompetency(@Param("fromDate") LocalDate fromDate);

    @Query("SELECT tcm.competency.id, ot.employee.id, SUM(ot.hours) " +
           "FROM OdooTimesheet ot " +
           "JOIN TagCompetencyMapping tcm ON ot.tagNames LIKE CONCAT('%', tcm.odooTagName, '%') " +
           "WHERE ot.date >= :fromDate " +
           "GROUP BY tcm.competency.id, ot.employee.id")
    List<Object[]> getHoursPerEmployeePerCompetency(@Param("fromDate") LocalDate fromDate);

    @Query("SELECT DISTINCT ot.tagNames FROM OdooTimesheet ot WHERE ot.tagNames IS NOT NULL")
    List<String> findDistinctTagNames();
}
