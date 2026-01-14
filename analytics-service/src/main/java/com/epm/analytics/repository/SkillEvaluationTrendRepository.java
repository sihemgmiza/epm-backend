package com.epm.analytics.repository;

import com.epm.analytics.entity.SkillEvaluationTrend;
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
public interface SkillEvaluationTrendRepository extends JpaRepository<SkillEvaluationTrend, UUID> {

    /**
     * Récupérer les tendances pour un collaborateur
     * RG-DTE-01: Période par défaut = date de première évaluation
     */
    @Query("SELECT t FROM SkillEvaluationTrend t WHERE t.employeeId = :employeeId " +
           "AND t.evaluationDate BETWEEN :startDate AND :endDate " +
           "ORDER BY t.competencyName, t.evaluationDate")
    List<SkillEvaluationTrend> findByEmployeeAndPeriod(
        @Param("employeeId") UUID employeeId,
        @Param("startDate") LocalDate startDate,
        @Param("endDate") LocalDate endDate);

    /**
     * Filtrer par catégorie
     * RG-DTE-02: Catégories (Soft, Hard, Product) définies dans competency_category
     */
    @Query("SELECT t FROM SkillEvaluationTrend t WHERE t.employeeId = :employeeId " +
           "AND t.evaluationDate BETWEEN :startDate AND :endDate " +
           "AND t.category IN :categories ORDER BY t.competencyName, t.evaluationDate")
    List<SkillEvaluationTrend> findByEmployeeAndPeriodAndCategories(
        @Param("employeeId") UUID employeeId,
        @Param("startDate") LocalDate startDate,
        @Param("endDate") LocalDate endDate,
        @Param("categories") List<String> categories);

    /**
     * Récupérer les tendances pour plusieurs collaborateurs (comparaison)
     * RG-DTE-05: Maximum 5 collaborateurs comparables simultanément
     */
    @Query("SELECT t FROM SkillEvaluationTrend t WHERE t.employeeId IN :employeeIds " +
           "AND t.evaluationDate BETWEEN :startDate AND :endDate " +
           "ORDER BY t.employeeId, t.competencyName, t.evaluationDate")
    List<SkillEvaluationTrend> findByEmployeesAndPeriod(
        @Param("employeeIds") List<UUID> employeeIds,
        @Param("startDate") LocalDate startDate,
        @Param("endDate") LocalDate endDate);

    /**
     * Récupérer les tendances par département
     * RG-DTE-08: Manager ne peut comparer que collaborateurs de son département
     */
    @Query("SELECT t FROM SkillEvaluationTrend t WHERE t.departmentId = :departmentId " +
           "AND t.evaluationDate BETWEEN :startDate AND :endDate " +
           "ORDER BY t.employeeName, t.competencyName, t.evaluationDate")
    List<SkillEvaluationTrend> findByDepartmentAndPeriod(
        @Param("departmentId") UUID departmentId,
        @Param("startDate") LocalDate startDate,
        @Param("endDate") LocalDate endDate);

    /**
     * Récupérer la première date d'évaluation d'un collaborateur
     */
    @Query("SELECT MIN(t.evaluationDate) FROM SkillEvaluationTrend t WHERE t.employeeId = :employeeId")
    LocalDate findFirstEvaluationDate(@Param("employeeId") UUID employeeId);

    /**
     * Statistiques par catégorie pour un collaborateur
     */
    @Query("SELECT t.category, AVG(t.level), AVG(t.progression), COUNT(DISTINCT t.competencyId) " +
           "FROM SkillEvaluationTrend t WHERE t.employeeId = :employeeId " +
           "AND t.evaluationDate BETWEEN :startDate AND :endDate " +
           "GROUP BY t.category")
    List<Object[]> getCategoryStats(
        @Param("employeeId") UUID employeeId,
        @Param("startDate") LocalDate startDate,
        @Param("endDate") LocalDate endDate);

    /**
     * Liste des collaborateurs d'un département avec leurs stats
     * RG-DTE-06: Par défaut, 5 premiers collaborateurs (ordre alphabétique)
     */
    @Query("SELECT DISTINCT t.employeeId, t.employeeName, AVG(t.level), AVG(t.progression) " +
           "FROM SkillEvaluationTrend t WHERE t.departmentId = :departmentId " +
           "GROUP BY t.employeeId, t.employeeName ORDER BY t.employeeName")
    Page<Object[]> findEmployeesWithStatsByDepartment(
        @Param("departmentId") UUID departmentId, 
        Pageable pageable);

    /**
     * Récupérer toutes les compétences distinctes évaluées
     */
    @Query("SELECT DISTINCT t.competencyId, t.competencyName, t.category " +
           "FROM SkillEvaluationTrend t WHERE t.employeeId = :employeeId " +
           "ORDER BY t.category, t.competencyName")
    List<Object[]> findDistinctCompetenciesByEmployee(@Param("employeeId") UUID employeeId);
}
