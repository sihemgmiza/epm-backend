package com.epm.interview.service;

import com.epm.interview.dto.*;
import com.epm.interview.entity.*;
import com.epm.interview.repository.*;
import com.epm.common.exception.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.*;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class InterviewService {

    private final InterviewTemplateRepository templateRepository;
    private final TemplateSectionRepository sectionRepository;
    private final TemplateQuestionRepository questionRepository;
    private final InterviewCampaignRepository campaignRepository;
    private final InterviewRepository interviewRepository;
    private final InterviewResponseRepository responseRepository;
    private final InterviewSignatureRepository signatureRepository;
    private final InterviewReminderRepository reminderRepository;

    // ============ TEMPLATE OPERATIONS ============
    
    @Cacheable(value = "templates", key = "'all'")
    @Transactional(readOnly = true)
    public List<TemplateDTO> getAllTemplates() {
        return templateRepository.findByIsActiveTrueOrderByNameAsc()
            .stream().map(this::toTemplateDTO).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public TemplateDTO getTemplateById(UUID id) {
        InterviewTemplate template = templateRepository.findByIdWithSectionsAndQuestions(id)
            .orElseThrow(() -> new ResourceNotFoundException("Template", "id", id));
        return toTemplateDTOFull(template);
    }

    @CacheEvict(value = "templates", allEntries = true)
    public TemplateDTO createTemplate(TemplateCreateDTO dto) {
        if (templateRepository.existsByCode(dto.getCode())) {
            throw new DuplicateResourceException("Template", "code", dto.getCode());
        }
        
        InterviewTemplate template = InterviewTemplate.builder()
            .code(dto.getCode())
            .name(dto.getName())
            .description(dto.getDescription())
            .interviewType(InterviewTemplate.InterviewType.valueOf(dto.getInterviewType()))
            .requiresManagerValidation(dto.getRequiresManagerValidation() != null ? dto.getRequiresManagerValidation() : true)
            .requiresHrValidation(dto.getRequiresHrValidation() != null ? dto.getRequiresHrValidation() : false)
            .isActive(true)
            .versionNumber(1)
            .build();
        
        template = templateRepository.save(template);
        
        if (dto.getSections() != null) {
            for (SectionCreateDTO sectionDto : dto.getSections()) {
                createSection(template.getId(), sectionDto);
            }
        }
        
        return getTemplateById(template.getId());
    }

    public SectionDTO createSection(UUID templateId, SectionCreateDTO dto) {
        InterviewTemplate template = templateRepository.findById(templateId)
            .orElseThrow(() -> new ResourceNotFoundException("Template", "id", templateId));
        
        TemplateSection section = TemplateSection.builder()
            .template(template)
            .title(dto.getTitle())
            .description(dto.getDescription())
            .sectionOrder(dto.getSectionOrder())
            .isMandatory(dto.getIsMandatory() != null ? dto.getIsMandatory() : true)
            .weight(dto.getWeight())
            .build();
        
        section = sectionRepository.save(section);
        
        if (dto.getQuestions() != null) {
            for (QuestionCreateDTO qDto : dto.getQuestions()) {
                createQuestion(section.getId(), qDto);
            }
        }
        
        return toSectionDTO(section);
    }

    public QuestionDTO createQuestion(UUID sectionId, QuestionCreateDTO dto) {
        TemplateSection section = sectionRepository.findById(sectionId)
            .orElseThrow(() -> new ResourceNotFoundException("Section", "id", sectionId));
        
        TemplateQuestion question = TemplateQuestion.builder()
            .section(section)
            .question(dto.getQuestion())
            .questionOrder(dto.getQuestionOrder())
            .questionType(TemplateQuestion.QuestionType.valueOf(dto.getQuestionType()))
            .isMandatory(dto.getIsMandatory() != null ? dto.getIsMandatory() : true)
            .options(dto.getOptions())
            .minValue(dto.getMinValue())
            .maxValue(dto.getMaxValue())
            .helpText(dto.getHelpText())
            .build();
        
        return toQuestionDTO(questionRepository.save(question));
    }

    // ============ CAMPAIGN OPERATIONS ============
    
    @Transactional(readOnly = true)
    public List<CampaignDTO> getActiveCampaigns() {
        return campaignRepository.findActiveCampaigns(LocalDate.now())
            .stream().map(this::toCampaignDTO).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public CampaignDTO getCampaignById(UUID id) {
        return toCampaignDTO(campaignRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Campaign", "id", id)));
    }

    public CampaignDTO createCampaign(CampaignCreateDTO dto) {
        InterviewTemplate template = templateRepository.findById(dto.getTemplateId())
            .orElseThrow(() -> new ResourceNotFoundException("Template", "id", dto.getTemplateId()));
        
        InterviewCampaign campaign = InterviewCampaign.builder()
            .name(dto.getName())
            .description(dto.getDescription())
            .template(template)
            .startDate(dto.getStartDate())
            .endDate(dto.getEndDate())
            .status(InterviewCampaign.CampaignStatus.DRAFT)
            .targetCriteria(dto.getTargetCriteria())
            .reminderDaysBefore(dto.getReminderDaysBefore() != null ? dto.getReminderDaysBefore() : 7)
            .completedCount(0)
            .build();
        
        return toCampaignDTO(campaignRepository.save(campaign));
    }

    public CampaignDTO launchCampaign(UUID campaignId) {
        InterviewCampaign campaign = campaignRepository.findById(campaignId)
            .orElseThrow(() -> new ResourceNotFoundException("Campaign", "id", campaignId));
        
        if (campaign.getStatus() != InterviewCampaign.CampaignStatus.DRAFT) {
            throw new BusinessRuleException("Campaign must be in DRAFT status to launch");
        }
        
        campaign.setStatus(InterviewCampaign.CampaignStatus.ACTIVE);
        return toCampaignDTO(campaignRepository.save(campaign));
    }

    // ============ INTERVIEW OPERATIONS ============
    
    @Transactional(readOnly = true)
    public InterviewDTO getInterviewById(UUID id) {
        Interview interview = interviewRepository.findByIdWithResponses(id)
            .orElseThrow(() -> new ResourceNotFoundException("Interview", "id", id));
        return toInterviewDTOFull(interview);
    }

    @Transactional(readOnly = true)
    public Page<InterviewDTO> getInterviewsByEmployee(UUID employeeId, Pageable pageable) {
        return interviewRepository.findByEmployeeIdPaged(employeeId, pageable)
            .map(this::toInterviewDTO);
    }

    @Transactional(readOnly = true)
    public List<InterviewDTO> getPendingInterviewsForManager(UUID managerId) {
        return interviewRepository.findPendingByManager(managerId)
            .stream().map(this::toInterviewDTO).collect(Collectors.toList());
    }

    public InterviewDTO createInterview(InterviewCreateDTO dto) {
        InterviewTemplate template = templateRepository.findById(dto.getTemplateId())
            .orElseThrow(() -> new ResourceNotFoundException("Template", "id", dto.getTemplateId()));
        
        Interview interview = Interview.builder()
            .template(template)
            .scheduledDate(dto.getScheduledDate())
            .status(Interview.InterviewStatus.SCHEDULED)
            .employeePreparationCompleted(false)
            .managerPreparationCompleted(false)
            .build();
        
        if (dto.getCampaignId() != null) {
            InterviewCampaign campaign = campaignRepository.findById(dto.getCampaignId())
                .orElseThrow(() -> new ResourceNotFoundException("Campaign", "id", dto.getCampaignId()));
            interview.setCampaign(campaign);
        }
        
        return toInterviewDTO(interviewRepository.save(interview));
    }

    public InterviewDTO updateInterview(UUID id, InterviewUpdateDTO dto) {
        Interview interview = interviewRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Interview", "id", id));
        
        if (dto.getScheduledDate() != null) interview.setScheduledDate(dto.getScheduledDate());
        if (dto.getStatus() != null) interview.setStatus(Interview.InterviewStatus.valueOf(dto.getStatus()));
        if (dto.getOverallRating() != null) interview.setOverallRating(dto.getOverallRating());
        if (dto.getManagerComments() != null) interview.setManagerComments(dto.getManagerComments());
        if (dto.getEmployeeComments() != null) interview.setEmployeeComments(dto.getEmployeeComments());
        if (dto.getActionPlan() != null) interview.setActionPlan(dto.getActionPlan());
        
        return toInterviewDTO(interviewRepository.save(interview));
    }

    public ResponseDTO addResponse(UUID interviewId, ResponseCreateDTO dto) {
        Interview interview = interviewRepository.findById(interviewId)
            .orElseThrow(() -> new ResourceNotFoundException("Interview", "id", interviewId));
        
        TemplateQuestion question = questionRepository.findById(dto.getQuestionId())
            .orElseThrow(() -> new ResourceNotFoundException("Question", "id", dto.getQuestionId()));
        
        InterviewResponse response = InterviewResponse.builder()
            .interview(interview)
            .question(question)
            .respondentType(InterviewResponse.RespondentType.valueOf(dto.getRespondentType()))
            .textResponse(dto.getTextResponse())
            .numericResponse(dto.getNumericResponse())
            .jsonResponse(dto.getJsonResponse())
            .respondedAt(LocalDateTime.now())
            .build();
        
        return toResponseDTO(responseRepository.save(response));
    }

    public SignatureDTO signInterview(UUID interviewId, SignatureCreateDTO dto) {
        Interview interview = interviewRepository.findById(interviewId)
            .orElseThrow(() -> new ResourceNotFoundException("Interview", "id", interviewId));
        
        InterviewSignature.SignerRole role = InterviewSignature.SignerRole.valueOf(dto.getSignerRole());
        
        if (signatureRepository.existsByInterviewIdAndSignerRole(interviewId, role)) {
            throw new BusinessRuleException("Interview already signed by " + role);
        }
        
        InterviewSignature signature = InterviewSignature.builder()
            .interview(interview)
            .signerRole(role)
            .signedAt(LocalDateTime.now())
            .comments(dto.getComments())
            .signatureHash(UUID.randomUUID().toString())
            .build();
        
        signature = signatureRepository.save(signature);
        
        // Check if all required signatures are complete
        updateInterviewStatusAfterSignature(interview);
        
        return toSignatureDTO(signature);
    }

    private void updateInterviewStatusAfterSignature(Interview interview) {
        boolean hasEmployeeSig = signatureRepository.existsByInterviewIdAndSignerRole(
            interview.getId(), InterviewSignature.SignerRole.EMPLOYEE);
        boolean hasManagerSig = signatureRepository.existsByInterviewIdAndSignerRole(
            interview.getId(), InterviewSignature.SignerRole.MANAGER);
        
        if (hasEmployeeSig && hasManagerSig) {
            if (interview.getTemplate().getRequiresHrValidation()) {
                interview.setStatus(Interview.InterviewStatus.PENDING_VALIDATION);
            } else {
                interview.setStatus(Interview.InterviewStatus.VALIDATED);
                if (interview.getCampaign() != null) {
                    interview.getCampaign().setCompletedCount(
                        interview.getCampaign().getCompletedCount() + 1);
                }
            }
            interview.setActualDate(LocalDateTime.now());
            interviewRepository.save(interview);
        }
    }

    // ============ DASHBOARD ============
    
    @Transactional(readOnly = true)
    public InterviewDashboardDTO getDashboard() {
        Map<String, Integer> byStatus = interviewRepository.countByStatus().stream()
            .collect(Collectors.toMap(arr -> arr[0].toString(), arr -> ((Long) arr[1]).intValue()));
        
        Map<String, Integer> byType = interviewRepository.countByType().stream()
            .collect(Collectors.toMap(arr -> arr[0].toString(), arr -> ((Long) arr[1]).intValue()));
        
        Double avgRating = interviewRepository.findAverageRating();
        
        return InterviewDashboardDTO.builder()
            .totalCampaigns((int) campaignRepository.count())
            .activeCampaigns(campaignRepository.countActiveCampaigns().intValue())
            .totalInterviews((int) interviewRepository.count())
            .pendingInterviews(byStatus.getOrDefault("SCHEDULED", 0) + byStatus.getOrDefault("PREPARATION", 0))
            .completedInterviews(byStatus.getOrDefault("VALIDATED", 0))
            .overdueInterviews(interviewRepository.findOverdue(LocalDateTime.now()).size())
            .averageRating(avgRating != null ? BigDecimal.valueOf(avgRating) : null)
            .interviewsByStatus(byStatus)
            .interviewsByType(byType)
            .activeCampaignsList(getActiveCampaigns())
            .build();
    }

    // ============ MAPPING METHODS ============
    
    private TemplateDTO toTemplateDTO(InterviewTemplate e) {
        return TemplateDTO.builder()
            .id(e.getId()).code(e.getCode()).name(e.getName()).description(e.getDescription())
            .interviewType(e.getInterviewType().name()).isActive(e.getIsActive())
            .versionNumber(e.getVersionNumber())
            .requiresManagerValidation(e.getRequiresManagerValidation())
            .requiresHrValidation(e.getRequiresHrValidation())
            .build();
    }

    private TemplateDTO toTemplateDTOFull(InterviewTemplate e) {
        TemplateDTO dto = toTemplateDTO(e);
        dto.setSections(e.getSections().stream().map(this::toSectionDTOFull).collect(Collectors.toList()));
        return dto;
    }

    private SectionDTO toSectionDTO(TemplateSection e) {
        return SectionDTO.builder()
            .id(e.getId()).title(e.getTitle()).description(e.getDescription())
            .sectionOrder(e.getSectionOrder()).isMandatory(e.getIsMandatory()).weight(e.getWeight())
            .build();
    }

    private SectionDTO toSectionDTOFull(TemplateSection e) {
        SectionDTO dto = toSectionDTO(e);
        dto.setQuestions(e.getQuestions().stream().map(this::toQuestionDTO).collect(Collectors.toList()));
        return dto;
    }

    private QuestionDTO toQuestionDTO(TemplateQuestion e) {
        return QuestionDTO.builder()
            .id(e.getId()).question(e.getQuestion()).questionOrder(e.getQuestionOrder())
            .questionType(e.getQuestionType().name()).isMandatory(e.getIsMandatory())
            .options(e.getOptions()).minValue(e.getMinValue()).maxValue(e.getMaxValue())
            .helpText(e.getHelpText())
            .build();
    }

    private CampaignDTO toCampaignDTO(InterviewCampaign e) {
        int progress = e.getTargetCount() != null && e.getTargetCount() > 0 
            ? (e.getCompletedCount() * 100) / e.getTargetCount() : 0;
        return CampaignDTO.builder()
            .id(e.getId()).name(e.getName()).description(e.getDescription())
            .templateId(e.getTemplate().getId()).templateName(e.getTemplate().getName())
            .startDate(e.getStartDate()).endDate(e.getEndDate()).status(e.getStatus().name())
            .targetCriteria(e.getTargetCriteria()).targetCount(e.getTargetCount())
            .completedCount(e.getCompletedCount()).progressPercent(progress)
            .reminderDaysBefore(e.getReminderDaysBefore())
            .build();
    }

    private InterviewDTO toInterviewDTO(Interview e) {
        return InterviewDTO.builder()
            .id(e.getId())
            .campaignId(e.getCampaign() != null ? e.getCampaign().getId() : null)
            .campaignName(e.getCampaign() != null ? e.getCampaign().getName() : null)
            .templateId(e.getTemplate().getId()).templateName(e.getTemplate().getName())
            .employeeId(e.getEmployee().getId())
            .employeeName(e.getEmployee().getFirstName() + " " + e.getEmployee().getLastName())
            .managerId(e.getManager().getId())
            .managerName(e.getManager().getFirstName() + " " + e.getManager().getLastName())
            .scheduledDate(e.getScheduledDate()).actualDate(e.getActualDate())
            .status(e.getStatus().name())
            .employeePreparationCompleted(e.getEmployeePreparationCompleted())
            .managerPreparationCompleted(e.getManagerPreparationCompleted())
            .overallRating(e.getOverallRating())
            .managerComments(e.getManagerComments()).employeeComments(e.getEmployeeComments())
            .actionPlan(e.getActionPlan())
            .build();
    }

    private InterviewDTO toInterviewDTOFull(Interview e) {
        InterviewDTO dto = toInterviewDTO(e);
        dto.setResponses(e.getResponses().stream().map(this::toResponseDTO).collect(Collectors.toList()));
        dto.setSignatures(e.getSignatures().stream().map(this::toSignatureDTO).collect(Collectors.toList()));
        return dto;
    }

    private ResponseDTO toResponseDTO(InterviewResponse e) {
        return ResponseDTO.builder()
            .id(e.getId()).questionId(e.getQuestion().getId())
            .questionText(e.getQuestion().getQuestion())
            .respondentType(e.getRespondentType().name())
            .textResponse(e.getTextResponse()).numericResponse(e.getNumericResponse())
            .jsonResponse(e.getJsonResponse()).respondedAt(e.getRespondedAt())
            .build();
    }

    private SignatureDTO toSignatureDTO(InterviewSignature e) {
        return SignatureDTO.builder()
            .id(e.getId()).signerId(e.getSigner().getId())
            .signerName(e.getSigner().getFirstName() + " " + e.getSigner().getLastName())
            .signerRole(e.getSignerRole().name()).signedAt(e.getSignedAt())
            .comments(e.getComments())
            .build();
    }
}
