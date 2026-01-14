package com.epm.competency.repository;

import com.epm.competency.entity.EmployeeSkillMetric;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface EmployeeSkillMetricRepository extends JpaRepository<EmployeeSkillMetric, UUID> {

    List<EmployeeSkillMetric> findByEmployeeId(UUID employeeId);

    List<EmployeeSkillMetric> findByCompetencyId(UUID competencyId);

    @Query("SELECT m FROM EmployeeSkillMetric m WHERE m.employee.id = :employeeId AND m.isPracticed = true")
    List<EmployeeSkillMetric> findPracticedSkillsByEmployee(@Param("employeeId") UUID employeeId);

    @Query("SELECT m FROM EmployeeSkillMetric m WHERE m.practiceScore >= :minScore ORDER BY m.practiceScore DESC")
    List<EmployeeSkillMetric> findByMinScore(@Param("minScore") Integer minScore);
}
