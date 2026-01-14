package com.epm.interview.entity;

import com.epm.common.entity.BaseEntity;
import com.epm.common.entity.Employee;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "interview_signature")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InterviewSignature extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "interview_id", nullable = false)
    private Interview interview;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "signer_id", nullable = false)
    private Employee signer;

    @Enumerated(EnumType.STRING)
    @Column(name = "signer_role", nullable = false, length = 20)
    private SignerRole signerRole;

    @Column(name = "signed_at", nullable = false)
    private LocalDateTime signedAt;

    @Column(name = "signature_hash", length = 256)
    private String signatureHash;

    @Column(columnDefinition = "TEXT")
    private String comments;

    @Column(name = "ip_address", length = 45)
    private String ipAddress;

    public enum SignerRole {
        EMPLOYEE, MANAGER, HR_VALIDATOR
    }
}
