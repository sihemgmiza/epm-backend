package com.epm.user.repository;

import com.epm.user.entity.SysRole;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SysRoleRepository extends JpaRepository<SysRole, java.util.UUID> {

    Optional<SysRole> findByCode(String code);

    boolean existsByCode(String code);

    @Query("SELECT r FROM SysRole r WHERE r.isActive = true ORDER BY r.name")
    List<SysRole> findAllActive();

    @Query("SELECT r FROM SysRole r LEFT JOIN FETCH r.users WHERE r.id = :id")
    Optional<SysRole> findByIdWithUsers(@Param("id") java.util.UUID id);

    @Query(value = "SELECT * FROM sys_role r WHERE r.permissions @> to_jsonb(ARRAY[:permission]::text[])", nativeQuery = true)
    List<SysRole> findByPermission(@Param("permission") String permission);

    @Query("""
        SELECT r FROM SysRole r
        WHERE (:search IS NULL OR LOWER(r.name) LIKE LOWER(CONCAT('%', :search, '%'))
               OR LOWER(r.code) LIKE LOWER(CONCAT('%', :search, '%')))
        """)
    Page<SysRole> search(@Param("search") String search, Pageable pageable);
}
