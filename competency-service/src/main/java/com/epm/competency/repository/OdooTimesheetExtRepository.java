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
public interface OdooTimesheetExtRepository extends JpaRepository<OdooTimesheet, UUID> {

    @Query(value = """
        SELECT tcm.competency_id, SUM(ot.hours), COUNT(DISTINCT ot.employee_id)
        FROM odoo_timesheet ot
        JOIN tag_competency_mapping tcm ON tcm.odoo_tag_name = ANY(string_to_array(ot.tag_names, ','))
        WHERE ot.date >= :fromDate
        GROUP BY tcm.competency_id
        ORDER BY SUM(ot.hours) DESC
        """, nativeQuery = true)
    List<Object[]> sumHoursByCompetency(@Param("fromDate") LocalDate fromDate);

    @Query(value = """
        SELECT tcm.competency_id, ot.employee_id, SUM(ot.hours)
        FROM odoo_timesheet ot
        JOIN tag_competency_mapping tcm ON tcm.odoo_tag_name = ANY(string_to_array(ot.tag_names, ','))
        WHERE ot.date >= :fromDate
        GROUP BY tcm.competency_id, ot.employee_id
        """, nativeQuery = true)
    List<Object[]> getHoursPerEmployeePerCompetency(@Param("fromDate") LocalDate fromDate);

    @Query(value = """
        SELECT DISTINCT unnest(string_to_array(tag_names, ',')) as tag
        FROM odoo_timesheet
        WHERE tag_names IS NOT NULL AND tag_names != ''
        """, nativeQuery = true)
    List<String> findDistinctTagNames();

    @Query(value = """
        SELECT
            COUNT(*) as total_entries,
            COUNT(DISTINCT employee_id) as unique_employees,
            SUM(hours) as total_hours
        FROM odoo_timesheet
        WHERE date >= :fromDate AND date <= :toDate
        """, nativeQuery = true)
    Object[] getStatsByPeriod(@Param("fromDate") LocalDate fromDate, @Param("toDate") LocalDate toDate);

    @Query(value = """
        SELECT project_type, SUM(hours) as total_hours
        FROM odoo_timesheet
        WHERE date >= :fromDate
        GROUP BY project_type
        ORDER BY total_hours DESC
        """, nativeQuery = true)
    List<Object[]> sumHoursByProjectType(@Param("fromDate") LocalDate fromDate);

    @Query(value = """
        SELECT activity_type, SUM(hours) as total_hours
        FROM odoo_timesheet
        WHERE date >= :fromDate AND activity_type IS NOT NULL
        GROUP BY activity_type
        ORDER BY total_hours DESC
        """, nativeQuery = true)
    List<Object[]> sumHoursByActivityType(@Param("fromDate") LocalDate fromDate);

    @Query(value = """
        SELECT ot.employee_id, COUNT(*) as mentoring_entries, SUM(ot.hours) as mentoring_hours
        FROM odoo_timesheet ot
        WHERE ot.date >= :fromDate
          AND (
            ot.internal_task_category ILIKE '%MENTORING%'
            OR ot.task_name ~* 'Onboarding|Suivi stagiaire|Coaching|Parrainage|Mentorat'
          )
        GROUP BY ot.employee_id
        HAVING SUM(ot.hours) >= :minHours
        ORDER BY mentoring_hours DESC
        """, nativeQuery = true)
    List<Object[]> findActiveMentors(@Param("fromDate") LocalDate fromDate,
                                      @Param("minHours") BigDecimal minHours);

    @Query(value = """
        SELECT ot.employee_id, COUNT(*) as training_entries, SUM(ot.hours) as training_hours
        FROM odoo_timesheet ot
        WHERE ot.date >= :fromDate
          AND (
            ot.internal_task_category ILIKE '%TRAINER%'
            OR ot.task_name ~* 'Formation|Training|Workshop|Atelier'
          )
        GROUP BY ot.employee_id
        HAVING SUM(ot.hours) >= :minHours
        ORDER BY training_hours DESC
        """, nativeQuery = true)
    List<Object[]> findActiveTrainers(@Param("fromDate") LocalDate fromDate,
                                       @Param("minHours") BigDecimal minHours);
}
