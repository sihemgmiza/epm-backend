package com.epm.competency.repository;

import com.epm.common.entity.Employee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface EmployeeRepository extends JpaRepository<Employee, UUID> {

    Optional<Employee> findByEmployeeNumber(String employeeNumber);

    @Query("SELECT e FROM CommonEmployee e WHERE e.odooEmployeeId = :odooEmployeeId")
    Optional<Employee> findByOdooEmployeeId(@Param("odooEmployeeId") Integer odooEmployeeId);

    @Query("""
        SELECT e FROM CommonEmployee e
        WHERE e.isActive = true
        AND e.odooEmployeeId IS NOT NULL
        """)
    List<Employee> findWithOdooMapping();
}
