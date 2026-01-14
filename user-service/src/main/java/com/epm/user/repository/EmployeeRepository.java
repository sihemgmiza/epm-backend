package com.epm.user.repository;

import com.epm.user.entity.Employee;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface EmployeeRepository extends JpaRepository<Employee, UUID> {

    Optional<Employee> findByEmployeeCode(String employeeCode);

    // Alias for compatibility with services using employeeNumber
    default Optional<Employee> findByEmployeeNumber(String employeeNumber) {
        return findByEmployeeCode(employeeNumber);
    }

    Optional<Employee> findByEmail(String email);

    boolean existsByEmployeeCode(String employeeCode);

    boolean existsByEmail(String email);

    @Query("SELECT e FROM Employee e WHERE e.isActive = true")
    Page<Employee> findAllActive(Pageable pageable);

    @Query("SELECT e FROM Employee e WHERE e.department.id = :deptId AND e.isActive = true")
    List<Employee> findByDepartmentId(@Param("deptId") UUID deptId);

    @Query("SELECT e FROM Employee e WHERE e.manager.id = :managerId AND e.isActive = true")
    List<Employee> findByManagerId(@Param("managerId") UUID managerId);

    @Query("SELECT e FROM Employee e WHERE e.sysUser IS NULL AND e.isActive = true")
    List<Employee> findWithoutSystemUser();

    @Query("SELECT COUNT(e) FROM Employee e WHERE e.department.id = :deptId AND e.isActive = true")
    long countByDepartmentId(@Param("deptId") UUID deptId);

    @Query("""
        SELECT e FROM Employee e
        WHERE (:search IS NULL OR :search = ''
               OR LOWER(e.firstName) LIKE LOWER(CONCAT('%', CAST(:search AS string), '%'))
               OR LOWER(e.lastName) LIKE LOWER(CONCAT('%', CAST(:search AS string), '%'))
               OR LOWER(COALESCE(e.email, '')) LIKE LOWER(CONCAT('%', CAST(:search AS string), '%')))
        AND (:departmentId IS NULL OR e.department.id = :departmentId)
        AND (:isActive IS NULL OR e.isActive = :isActive)
        """)
    Page<Employee> search(@Param("search") String search,
                          @Param("departmentId") UUID departmentId,
                          @Param("isActive") Boolean isActive,
                          Pageable pageable);

    @Query("""
        SELECT e FROM Employee e
        WHERE e.isActive = true
        AND e.odooUserId IS NOT NULL
        """)
    List<Employee> findWithOdooMapping();

    @Query("SELECT e FROM Employee e WHERE e.odooUserId = :odooUserId")
    Optional<Employee> findByOdooUserId(@Param("odooUserId") Integer odooUserId);
}
