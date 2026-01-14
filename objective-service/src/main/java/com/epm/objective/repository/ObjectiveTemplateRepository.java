package com.epm.objective.repository;

import com.epm.objective.entity.ObjectiveCategory;
import com.epm.objective.entity.ObjectiveTemplate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface ObjectiveTemplateRepository extends JpaRepository<ObjectiveTemplate, UUID> {

    List<ObjectiveTemplate> findByIsActiveTrueOrderByName();

    List<ObjectiveTemplate> findByIsActiveTrue();

    List<ObjectiveTemplate> findByDepartmentIdAndIsActiveTrue(UUID departmentId);

    @Query("SELECT t FROM ObjectiveTemplate t WHERE t.isActive = true AND " +
           "(t.departmentId = :deptId OR t.jobFamilyId = :jfId) ORDER BY t.name")
    List<ObjectiveTemplate> findByDepartmentOrJobFamily(@Param("deptId") UUID departmentId, @Param("jfId") UUID jobFamilyId);

    List<ObjectiveTemplate> findByCategoryAndIsActiveTrue(ObjectiveCategory category);

    @Query("SELECT t FROM ObjectiveTemplate t WHERE t.isActive = true AND " +
           "(t.departmentId = :deptId OR t.departmentId IS NULL) ORDER BY t.name")
    List<ObjectiveTemplate> findByDepartmentOrGlobal(@Param("deptId") UUID departmentId);

    @Query("SELECT t FROM ObjectiveTemplate t WHERE t.isActive = true AND " +
           "(t.jobFamilyId = :jfId OR t.jobFamilyId IS NULL) ORDER BY t.name")
    List<ObjectiveTemplate> findByJobFamilyOrGlobal(@Param("jfId") UUID jobFamilyId);
}
