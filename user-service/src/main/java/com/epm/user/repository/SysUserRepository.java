package com.epm.user.repository;

import com.epm.user.entity.SysUser;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface SysUserRepository extends JpaRepository<SysUser, UUID> {

    Optional<SysUser> findByUsername(String username);

    Optional<SysUser> findByEmail(String email);

    Optional<SysUser> findByUsernameOrEmail(String username, String email);

    @Query("SELECT u FROM SysUser u LEFT JOIN FETCH u.roles WHERE u.username = :username")
    Optional<SysUser> findByUsernameWithRoles(@Param("username") String username);

    @Query("SELECT u FROM SysUser u LEFT JOIN FETCH u.roles WHERE u.id = :id")
    Optional<SysUser> findByIdWithRoles(@Param("id") UUID id);

    boolean existsByUsername(String username);

    boolean existsByEmail(String email);

    @Query("SELECT u FROM SysUser u WHERE u.isActive = true")
    Page<SysUser> findAllActive(Pageable pageable);

    @Query("SELECT u FROM SysUser u JOIN u.roles r WHERE r.code = :code")
    List<SysUser> findByRoleCode(@Param("code") String code);

    @Query("SELECT u FROM SysUser u WHERE u.employee.department.id = :deptId")
    List<SysUser> findByDepartmentId(@Param("deptId") UUID deptId);

    @Query("SELECT u FROM SysUser u WHERE u.lockedUntil IS NOT NULL AND u.lockedUntil > CURRENT_TIMESTAMP")
    List<SysUser> findLockedAccounts();

    @Query("SELECT u FROM SysUser u WHERE u.lastLogin < :date AND u.isActive = true")
    List<SysUser> findInactiveUsers(@Param("date") LocalDateTime date);

    @Query("SELECT COUNT(u) FROM SysUser u WHERE u.isActive = true")
    long countActiveUsers();

    @Query("SELECT COUNT(u) FROM SysUser u JOIN u.roles r WHERE r.id = :roleId")
    long countUsersByRole(@Param("roleId") UUID roleId);

    @Query("""
        SELECT u FROM SysUser u
        WHERE (:search IS NULL OR LOWER(u.username) LIKE LOWER(CONCAT('%', :search, '%'))
               OR LOWER(u.email) LIKE LOWER(CONCAT('%', :search, '%')))
        AND (:isActive IS NULL OR u.isActive = :isActive)
        """)
    Page<SysUser> search(@Param("search") String search,
                         @Param("isActive") Boolean isActive,
                         Pageable pageable);
}
