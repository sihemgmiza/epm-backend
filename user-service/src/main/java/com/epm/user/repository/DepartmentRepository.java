package com.epm.user.repository;

import com.epm.user.entity.Department;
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
public interface DepartmentRepository extends JpaRepository<Department, UUID> {

    Optional<Department> findByDeptCode(String deptCode);

    boolean existsByDeptCode(String deptCode);

    @Query("SELECT d FROM Department d WHERE d.isActive = true ORDER BY d.deptName")
    List<Department> findAllActive();

    @Query("SELECT d FROM Department d WHERE d.parent IS NULL AND d.isActive = true")
    List<Department> findRootDepartments();

    @Query("SELECT d FROM Department d WHERE d.parent.id = :parentId AND d.isActive = true")
    List<Department> findByParentId(@Param("parentId") UUID parentId);

    @Query("SELECT d FROM Department d LEFT JOIN FETCH d.children WHERE d.id = :id")
    Optional<Department> findByIdWithChildren(@Param("id") UUID id);

    @Query("""
        SELECT d FROM Department d
        WHERE (:search IS NULL OR LOWER(d.deptName) LIKE LOWER(CONCAT('%', :search, '%'))
               OR LOWER(d.deptCode) LIKE LOWER(CONCAT('%', :search, '%')))
        """)
    Page<Department> search(@Param("search") String search, Pageable pageable);

    @Query("SELECT COUNT(e) FROM Employee e WHERE e.department.id = :deptId AND e.isActive = true")
    long countEmployees(@Param("deptId") UUID deptId);
}
