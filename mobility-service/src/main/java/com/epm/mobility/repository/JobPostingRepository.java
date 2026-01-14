package com.epm.mobility.repository;

import com.epm.mobility.entity.JobPosting;
import com.epm.mobility.entity.PostingStatus;
import com.epm.mobility.entity.PostingType;
import com.epm.mobility.entity.EmploymentType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface JobPostingRepository extends JpaRepository<JobPosting, UUID> {

    Optional<JobPosting> findByPostingCode(String postingCode);

    List<JobPosting> findByStatus(PostingStatus status);

    Page<JobPosting> findByStatus(PostingStatus status, Pageable pageable);

    List<JobPosting> findByHiringManagerId(UUID hiringManagerId);

    List<JobPosting> findByDepartmentId(UUID departmentId);

    @Query("SELECT jp FROM JobPosting jp WHERE jp.status = 'PUBLISHED' " +
           "AND jp.publicationDate <= :today AND (jp.closingDate IS NULL OR jp.closingDate >= :today)")
    List<JobPosting> findActivePostings(@Param("today") LocalDate today);

    @Query("SELECT jp FROM JobPosting jp WHERE jp.status = 'PUBLISHED' " +
           "AND jp.publicationDate <= :today AND (jp.closingDate IS NULL OR jp.closingDate >= :today) " +
           "AND (:departmentId IS NULL OR jp.departmentId = :departmentId) " +
           "AND (:locationId IS NULL OR jp.locationId = :locationId) " +
           "AND (:postingType IS NULL OR jp.postingType = :postingType) " +
           "AND (:employmentType IS NULL OR jp.employmentType = :employmentType) " +
           "AND (:remoteEligible IS NULL OR jp.isRemoteEligible = :remoteEligible)")
    Page<JobPosting> searchPostings(
            @Param("today") LocalDate today,
            @Param("departmentId") UUID departmentId,
            @Param("locationId") UUID locationId,
            @Param("postingType") PostingType postingType,
            @Param("employmentType") EmploymentType employmentType,
            @Param("remoteEligible") Boolean remoteEligible,
            Pageable pageable);

    @Query("SELECT jp FROM JobPosting jp WHERE jp.status = 'PUBLISHED' " +
           "AND (LOWER(jp.title) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
           "OR LOWER(jp.description) LIKE LOWER(CONCAT('%', :keyword, '%')))")
    List<JobPosting> searchByKeyword(@Param("keyword") String keyword);

    @Query("SELECT jp FROM JobPosting jp WHERE jp.closingDate = :date AND jp.status = 'PUBLISHED'")
    List<JobPosting> findPostingsClosingOn(@Param("date") LocalDate date);

    @Query("SELECT COUNT(jp) FROM JobPosting jp WHERE jp.status = :status")
    Long countByStatus(@Param("status") PostingStatus status);

    @Query("SELECT COUNT(jp) FROM JobPosting jp WHERE jp.hiringManagerId = :managerId AND jp.status = :status")
    Long countByHiringManagerAndStatus(@Param("managerId") UUID managerId, @Param("status") PostingStatus status);

    @Query("SELECT jp.departmentId, COUNT(jp) FROM JobPosting jp WHERE jp.status = 'PUBLISHED' GROUP BY jp.departmentId")
    List<Object[]> countOpenPostingsByDepartment();

    @Query("SELECT jp FROM JobPosting jp WHERE jp.status = 'PUBLISHED' " +
           "AND jp.closingDate < :today")
    List<JobPosting> findExpiredPostings(@Param("today") LocalDate today);

    boolean existsByPostingCode(String postingCode);
}
