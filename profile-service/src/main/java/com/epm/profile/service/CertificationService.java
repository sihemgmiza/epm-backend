package com.epm.profile.service;

import com.epm.common.exception.*;
import com.epm.profile.dto.*;
import com.epm.profile.entity.*;
import com.epm.profile.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class CertificationService {
    
    private final EmployeeCertificationRepository certRepository;
    
    @Transactional(readOnly = true)
    public List<EmployeeCertificationDTO> findByEmployeeId(UUID employeeId) {
        return certRepository.findByEmployeeId(employeeId).stream()
            .map(this::mapToDTO)
            .collect(Collectors.toList());
    }
    
    @Transactional(readOnly = true)
    public List<EmployeeCertificationDTO> findVerifiedByEmployeeId(UUID employeeId) {
        return certRepository.findVerifiedByEmployeeId(employeeId).stream()
            .map(this::mapToDTO)
            .collect(Collectors.toList());
    }
    
    @Transactional(readOnly = true)
    public List<EmployeeCertificationDTO> findPendingVerification() {
        return certRepository.findPendingVerification().stream()
            .map(this::mapToDTO)
            .collect(Collectors.toList());
    }
    
    @Transactional
    public EmployeeCertificationDTO create(CertificationCreateDTO dto) {
        EmployeeCertification cert = EmployeeCertification.builder()
            .employeeId(dto.getEmployeeId())
            .certificationName(dto.getCertificationName())
            .issuingOrganization(dto.getIssuingOrganization())
            .credentialId(dto.getCredentialId())
            .credentialUrl(dto.getCredentialUrl())
            .issueDate(dto.getIssueDate())
            .expiryDate(dto.getExpiryDate())
            .documentPath(dto.getDocumentPath())
            .relatedCompetencies(dto.getRelatedCompetencies())
            .verificationStatus("PENDING")
            .build();
        
        EmployeeCertification saved = certRepository.save(cert);
        log.info("Created certification {} for employee {}", dto.getCertificationName(), dto.getEmployeeId());
        return mapToDTO(saved);
    }
    
    @Transactional
    public EmployeeCertificationDTO verify(UUID id, CertificationVerifyDTO dto, UUID verifierId) {
        EmployeeCertification cert = certRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Certification", "id", id));
        
        cert.setVerificationStatus(dto.getVerificationStatus());
        cert.setVerifiedBy(verifierId);
        cert.setVerifiedAt(LocalDateTime.now());
        
        EmployeeCertification saved = certRepository.save(cert);
        log.info("Verified certification {} - status: {}", id, dto.getVerificationStatus());
        return mapToDTO(saved);
    }
    
    @Transactional(readOnly = true)
    public List<EmployeeCertificationDTO> findExpiringSoon(int days) {
        LocalDate start = LocalDate.now();
        LocalDate end = start.plusDays(days);
        return certRepository.findExpiringCertifications(start, end).stream()
            .map(this::mapToDTO)
            .collect(Collectors.toList());
    }
    
    private EmployeeCertificationDTO mapToDTO(EmployeeCertification cert) {
        return EmployeeCertificationDTO.builder()
            .id(cert.getId())
            .employeeId(cert.getEmployeeId())
            .certificationName(cert.getCertificationName())
            .issuingOrganization(cert.getIssuingOrganization())
            .credentialId(cert.getCredentialId())
            .credentialUrl(cert.getCredentialUrl())
            .issueDate(cert.getIssueDate())
            .expiryDate(cert.getExpiryDate())
            .verificationStatus(cert.getVerificationStatus())
            .verifiedBy(cert.getVerifiedBy())
            .verifiedAt(cert.getVerifiedAt())
            .documentPath(cert.getDocumentPath())
            .relatedCompetencies(cert.getRelatedCompetencies())
            .isValid(cert.isValid())
            .createdAt(cert.getCreatedAt())
            .build();
    }
}
