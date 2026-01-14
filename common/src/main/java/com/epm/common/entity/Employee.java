package com.epm.common.entity;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.time.LocalDate;

/**
 * Shared Employee entity used by services that don't have their own Employee entity.
 * Services like user-service have their own Employee entity with additional fields.
 */
@Entity(name = "CommonEmployee")
@Table(name = "employee")
@Getter @Setter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class Employee extends BaseEntity {

    @Column(name = "employee_number", unique = true, length = 50)
    private String employeeNumber;

    @Column(unique = true)
    private String email;

    @Column(name = "first_name", length = 100)
    private String firstName;

    @Column(name = "last_name", length = 100)
    private String lastName;

    @Column(name = "job_title", length = 150)
    private String jobTitle;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "department_id")
    private Department department;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "manager_id")
    private Employee manager;

    @Column(name = "hire_date")
    private LocalDate hireDate;

    @Column(name = "birth_date")
    private LocalDate birthDate;

    @Column(name = "employment_status", length = 20)
    @Enumerated(EnumType.STRING)
    @Builder.Default
    private EmploymentStatus employmentStatus = EmploymentStatus.ACTIVE;

    @Column(name = "contract_type", length = 20)
    private String contractType;

    @Column(name = "odoo_employee_id", unique = true)
    private Integer odooEmployeeId;

    @Column(name = "ldap_dn", length = 500)
    private String ldapDn;

    @Column(name = "photo_url", length = 500)
    private String photoUrl;

    @Column(length = 30)
    private String phone;

    @Column(length = 10)
    @Builder.Default
    private String locale = "fr";

    @Column(length = 50)
    @Builder.Default
    private String timezone = "Europe/Paris";

    public String getFullName() {
        return firstName + " " + lastName;
    }

    public enum EmploymentStatus {
        ACTIVE, INACTIVE, ON_LEAVE, TERMINATED, SUSPENDED
    }
}
