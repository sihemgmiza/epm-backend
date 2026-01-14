package com.epm.profile.repository;

import com.epm.profile.entity.EmployeeCertification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.*;

@Repository
public interface EmployeeCertificationRepository extends JpaRepository<EmployeeCertification, UUID> {

    List<EmployeeCertification> findByEmployeeId(UUID employeeId);

    @Query("SELECT c FROM EmployeeCertification c WHERE c.employeeId = :employeeId AND c.verificationStatus = 'VERIFIED'")
    List<EmployeeCertification> findVerifiedByEmployeeId(@Param("employeeId") UUID employeeId);

    @Query("SELECT c FROM EmployeeCertification c WHERE c.verificationStatus = 'PENDING'")
    List<EmployeeCertification> findPendingVerification();

    @Query("SELECT c FROM EmployeeCertification c WHERE c.expiryDate IS NOT NULL AND c.expiryDate < :date AND c.verificationStatus = 'VERIFIED'")
    List<EmployeeCertification> findExpiredCertifications(@Param("date") LocalDate date);

    @Query("SELECT c FROM EmployeeCertification c WHERE c.expiryDate BETWEEN :start AND :end AND c.verificationStatus = 'VERIFIED'")
    List<EmployeeCertification> findExpiringCertifications(@Param("start") LocalDate start, @Param("end") LocalDate end);

    @Query("SELECT c FROM EmployeeCertification c WHERE c.issuingOrganization = :org ORDER BY c.issueDate DESC")
    List<EmployeeCertification> findByIssuingOrganization(@Param("org") String organization);

    @Query("SELECT COUNT(c) FROM EmployeeCertification c WHERE c.employeeId = :employeeId AND c.verificationStatus = 'VERIFIED'")
    int countVerifiedByEmployeeId(@Param("employeeId") UUID employeeId);
}
