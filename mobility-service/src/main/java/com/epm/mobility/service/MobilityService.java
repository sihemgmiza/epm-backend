package com.epm.mobility.service;

import com.epm.mobility.dto.*;
import com.epm.mobility.entity.*;
import com.epm.mobility.repository.*;
import com.epm.common.exception.BusinessRuleException;
import com.epm.common.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.*;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class MobilityService {

    private final JobPostingRepository jobPostingRepository;
    private final PostingCompetencyRepository postingCompetencyRepository;
    private final MobilityApplicationRepository applicationRepository;
    private final ApplicationCompetencyMatchRepository competencyMatchRepository;
    private final ApplicationHistoryRepository historyRepository;
    private final MobilityWishRepository wishRepository;

    // ==================== JOB POSTING MANAGEMENT ====================

    public JobPostingDTO createJobPosting(CreateJobPostingRequest request) {
        // Generate posting code
        String postingCode = generatePostingCode(request.getDepartmentId());
        
        JobPosting posting = JobPosting.builder()
                .postingCode(postingCode)
                .title(request.getTitle())
                .description(request.getDescription())
                .departmentId(request.getDepartmentId())
                .locationId(request.getLocationId())
                .hiringManagerId(request.getHiringManagerId())
                .postingType(request.getPostingType())
                .employmentType(request.getEmploymentType())
                .careerLadderId(request.getCareerLadderId())
                .careerStepId(request.getCareerStepId())
                .salaryRangeMin(request.getSalaryRangeMin())
                .salaryRangeMax(request.getSalaryRangeMax())
                .currency(request.getCurrency())
                .publicationDate(request.getPublicationDate())
                .closingDate(request.getClosingDate())
                .positionsAvailable(request.getPositionsAvailable())
                .positionsFilled(0)
                .remoteEligible(request.getRemoteEligible())
                .remotePercentage(request.getRemotePercentage())
                .experienceRequired(request.getExperienceRequired())
                .educationRequired(request.getEducationRequired())
                .status(PostingStatus.DRAFT)
                .viewCount(0)
                .applicationCount(0)
                .build();
        
        posting = jobPostingRepository.save(posting);
        
        // Add required competencies
        if (request.getRequiredCompetencies() != null) {
            for (PostingCompetencyRequest compReq : request.getRequiredCompetencies()) {
                PostingCompetency comp = PostingCompetency.builder()
                        .posting(posting)
                        .competencyId(compReq.getCompetencyId())
                        .requiredLevel(compReq.getRequiredLevel())
                        .mandatory(compReq.getMandatory())
                        .weight(compReq.getWeight())
                        .build();
                postingCompetencyRepository.save(comp);
            }
        }
        
        log.info("Created job posting: {} - {}", postingCode, request.getTitle());
        return mapToJobPostingDTO(jobPostingRepository.findById(posting.getId()).orElseThrow());
    }

    public JobPostingDTO updateJobPosting(UUID postingId, UpdateJobPostingRequest request) {
        JobPosting posting = jobPostingRepository.findById(postingId)
                .orElseThrow(() -> new ResourceNotFoundException("JobPosting", "id", postingId));
        
        if (posting.getStatus() != PostingStatus.DRAFT) {
            throw new BusinessRuleException("Can only update postings in DRAFT status");
        }
        
        if (request.getTitle() != null) posting.setTitle(request.getTitle());
        if (request.getDescription() != null) posting.setDescription(request.getDescription());
        if (request.getDepartmentId() != null) posting.setDepartmentId(request.getDepartmentId());
        if (request.getLocationId() != null) posting.setLocationId(request.getLocationId());
        if (request.getEmploymentType() != null) posting.setEmploymentType(request.getEmploymentType());
        if (request.getSalaryRangeMin() != null) posting.setSalaryRangeMin(request.getSalaryRangeMin());
        if (request.getSalaryRangeMax() != null) posting.setSalaryRangeMax(request.getSalaryRangeMax());
        if (request.getPublicationDate() != null) posting.setPublicationDate(request.getPublicationDate());
        if (request.getClosingDate() != null) posting.setClosingDate(request.getClosingDate());
        if (request.getPositionsAvailable() != null) posting.setPositionsAvailable(request.getPositionsAvailable());
        if (request.getRemoteEligible() != null) posting.setRemoteEligible(request.getRemoteEligible());
        if (request.getRemotePercentage() != null) posting.setRemotePercentage(request.getRemotePercentage());
        
        return mapToJobPostingDTO(jobPostingRepository.save(posting));
    }

    public JobPostingDTO publishPosting(UUID postingId) {
        JobPosting posting = jobPostingRepository.findById(postingId)
                .orElseThrow(() -> new ResourceNotFoundException("JobPosting", "id", postingId));
        
        if (posting.getStatus() != PostingStatus.DRAFT) {
            throw new BusinessRuleException("Can only publish postings in DRAFT status");
        }
        
        // Validate posting has required fields
        if (posting.getTitle() == null || posting.getDescription() == null) {
            throw new BusinessRuleException("Posting must have title and description");
        }
        if (posting.getClosingDate() == null || posting.getClosingDate().isBefore(LocalDate.now())) {
            throw new BusinessRuleException("Closing date must be in the future");
        }
        
        posting.setStatus(PostingStatus.PUBLISHED);
        posting.setPublicationDate(LocalDate.now());
        
        log.info("Published job posting: {}", posting.getPostingCode());
        return mapToJobPostingDTO(jobPostingRepository.save(posting));
    }

    public JobPostingDTO closePosting(UUID postingId, String reason) {
        JobPosting posting = jobPostingRepository.findById(postingId)
                .orElseThrow(() -> new ResourceNotFoundException("JobPosting", "id", postingId));
        
        if (posting.getStatus() != PostingStatus.PUBLISHED) {
            throw new BusinessRuleException("Can only close published postings");
        }
        
        posting.setStatus(PostingStatus.CLOSED);
        posting.setClosingDate(LocalDate.now());
        
        log.info("Closed job posting: {} - Reason: {}", posting.getPostingCode(), reason);
        return mapToJobPostingDTO(jobPostingRepository.save(posting));
    }

    public JobPostingDTO fillPosting(UUID postingId) {
        JobPosting posting = jobPostingRepository.findById(postingId)
                .orElseThrow(() -> new ResourceNotFoundException("JobPosting", "id", postingId));
        
        posting.setStatus(PostingStatus.FILLED);
        log.info("Filled job posting: {}", posting.getPostingCode());
        return mapToJobPostingDTO(jobPostingRepository.save(posting));
    }

    @Cacheable(value = "jobPostings", key = "#postingId")
    @Transactional(readOnly = true)
    public JobPostingDTO getJobPosting(UUID postingId) {
        JobPosting posting = jobPostingRepository.findById(postingId)
                .orElseThrow(() -> new ResourceNotFoundException("JobPosting", "id", postingId));
        
        // Increment view count
        posting.setViewCount(posting.getViewCount() + 1);
        jobPostingRepository.save(posting);
        
        return mapToJobPostingDTO(posting);
    }

    @Transactional(readOnly = true)
    public Page<JobPostingDTO> getActivePostings(Pageable pageable) {
        return jobPostingRepository.findByStatus(PostingStatus.PUBLISHED, pageable)
                .map(this::mapToJobPostingDTO);
    }

    @Transactional(readOnly = true)
    public Page<JobPostingDTO> searchPostings(JobPostingSearchRequest request, Pageable pageable) {
        PostingType postingType = request.getPostingType() != null ?
                PostingType.valueOf(request.getPostingType()) : null;
        EmploymentType employmentType = request.getEmploymentType() != null ?
                EmploymentType.valueOf(request.getEmploymentType()) : null;
        LocalDate closingDateAfter = request.getClosingDateAfter() != null ?
                request.getClosingDateAfter() : LocalDate.now();
        return jobPostingRepository.searchPostings(
                closingDateAfter,
                request.getDepartmentId(),
                request.getLocationId(),
                postingType,
                employmentType,
                request.getRemoteOnly(),
                pageable
        ).map(this::mapToJobPostingDTO);
    }

    @Transactional(readOnly = true)
    public List<JobPostingDTO> getPostingsByHiringManager(UUID managerId) {
        return jobPostingRepository.findByHiringManagerId(managerId).stream()
                .map(this::mapToJobPostingDTO)
                .collect(Collectors.toList());
    }

    // ==================== APPLICATION MANAGEMENT ====================

    public ApplicationDTO submitApplication(UUID employeeId, SubmitApplicationRequest request) {
        JobPosting posting = jobPostingRepository.findById(request.getPostingId())
                .orElseThrow(() -> new ResourceNotFoundException("JobPosting", "id", request.getPostingId()));
        
        // Validate posting is open
        if (posting.getStatus() != PostingStatus.PUBLISHED) {
            throw new BusinessRuleException("Cannot apply to a posting that is not published");
        }
        if (posting.getClosingDate().isBefore(LocalDate.now())) {
            throw new BusinessRuleException("Application deadline has passed");
        }
        
        // Check if already applied
        if (applicationRepository.existsByEmployeeIdAndPostingId(employeeId, request.getPostingId())) {
            throw new BusinessRuleException("You have already applied to this posting");
        }
        
        // Generate application code
        String applicationCode = generateApplicationCode(posting.getPostingCode());
        
        MobilityApplication application = MobilityApplication.builder()
                .applicationCode(applicationCode)
                .posting(posting)
                .employeeId(employeeId)
                .motivationLetter(request.getMotivationLetter())
                .resumeUrl(request.getResumeUrl())
                .additionalDocuments(request.getAdditionalDocuments())
                .status(ApplicationStatus.SUBMITTED)
                .managerApprovalStatus(ApprovalStatus.PENDING)
                .appliedAt(LocalDateTime.now())
                .build();
        
        application = applicationRepository.save(application);
        
        // Calculate competency match
        calculateCompetencyMatch(application, posting);
        
        // Update posting application count
        posting.setApplicationCount(posting.getApplicationCount() + 1);
        jobPostingRepository.save(posting);
        
        // Record history
        recordApplicationHistory(application, null, ApplicationStatus.SUBMITTED, 
                employeeId, "Application submitted");
        
        log.info("Application submitted: {} for posting {}", applicationCode, posting.getPostingCode());
        return mapToApplicationDTO(applicationRepository.findById(application.getId()).orElseThrow());
    }

    public ApplicationDTO updateApplicationStatus(UUID applicationId, UpdateApplicationStatusRequest request, UUID updatedBy) {
        MobilityApplication application = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new ResourceNotFoundException("Application", "id", applicationId));

        ApplicationStatus oldStatus = application.getStatus();
        ApplicationStatus newStatus = request.getNewStatus() != null ?
                ApplicationStatus.valueOf(request.getNewStatus()) : oldStatus;

        // Validate status transition
        validateStatusTransition(oldStatus, newStatus);

        application.setStatus(newStatus);

        // Handle specific status updates
        switch (newStatus) {
            case UNDER_REVIEW:
                application.setHrReviewerId(updatedBy);
                application.setHrReviewDate(LocalDateTime.now());
                break;
            case INTERVIEW_SCHEDULED:
                application.setInterviewDate(request.getInterviewDate());
                application.setInterviewLocation(request.getInterviewLocation());
                application.setInterviewers(request.getInterviewers());
                break;
            case INTERVIEWED:
                if (request.getInterviewResult() != null) {
                    application.setInterviewResult(InterviewResult.valueOf(request.getInterviewResult()));
                }
                application.setInterviewFeedback(request.getInterviewFeedback());
                break;
            case OFFER_SENT:
                application.setOfferSentDate(LocalDateTime.now());
                break;
            case ACCEPTED:
                application.setOfferAccepted(true);
                application.setProposedStartDate(request.getStartDate());
                // Update posting positions filled
                JobPosting posting = application.getPosting();
                posting.setPositionsFilled(posting.getPositionsFilled() + 1);
                if (posting.getPositionsFilled() >= posting.getPositionsAvailable()) {
                    posting.setStatus(PostingStatus.FILLED);
                }
                jobPostingRepository.save(posting);
                break;
            case REJECTED:
                application.setRejectionReason(request.getComment());
                break;
        }
        
        application = applicationRepository.save(application);
        
        // Record history
        recordApplicationHistory(application, oldStatus, newStatus, updatedBy, request.getComment());
        
        log.info("Application {} status updated: {} -> {}", application.getApplicationCode(), oldStatus, newStatus);
        return mapToApplicationDTO(application);
    }

    public ApplicationDTO approveByManager(UUID applicationId, UUID managerId, boolean approved, String comment) {
        MobilityApplication application = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new ResourceNotFoundException("Application", "id", applicationId));
        
        if (application.getManagerApprovalStatus() != ApprovalStatus.PENDING) {
            throw new BusinessRuleException("Manager approval already processed");
        }
        
        application.setManagerApprovalStatus(approved ? 
                ApprovalStatus.APPROVED : ApprovalStatus.REJECTED);
        application.setManagerApprovalDate(LocalDateTime.now());
        application.setManagerComment(comment);
        
        if (approved) {
            application.setStatus(ApplicationStatus.MANAGER_APPROVAL);
        } else {
            application.setStatus(ApplicationStatus.REJECTED);
            application.setRejectionReason("Manager did not approve the internal transfer");
        }
        
        application = applicationRepository.save(application);
        
        recordApplicationHistory(application, ApplicationStatus.SUBMITTED,
                application.getStatus(), managerId, "Manager " + (approved ? "approved" : "rejected") + ": " + comment);
        
        log.info("Application {} manager approval: {}", application.getApplicationCode(), approved);
        return mapToApplicationDTO(application);
    }

    @Transactional(readOnly = true)
    public ApplicationDTO getApplication(UUID applicationId) {
        MobilityApplication application = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new ResourceNotFoundException("Application", "id", applicationId));
        return mapToApplicationDTO(application);
    }

    @Transactional(readOnly = true)
    public List<ApplicationDTO> getEmployeeApplications(UUID employeeId) {
        return applicationRepository.findByEmployeeId(employeeId).stream()
                .map(this::mapToApplicationDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public Page<ApplicationDTO> getPostingApplications(UUID postingId, Pageable pageable) {
        return applicationRepository.findByPostingId(postingId, pageable)
                .map(this::mapToApplicationDTO);
    }

    @Transactional(readOnly = true)
    public List<ApplicationDTO> getPendingManagerApprovals(UUID managerId) {
        return applicationRepository.findPendingManagerApprovals(managerId).stream()
                .map(this::mapToApplicationDTO)
                .collect(Collectors.toList());
    }

    public ApplicationDTO withdrawApplication(UUID applicationId, UUID employeeId, String reason) {
        MobilityApplication application = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new ResourceNotFoundException("Application", "id", applicationId));
        
        if (!application.getEmployeeId().equals(employeeId)) {
            throw new BusinessRuleException("You can only withdraw your own applications");
        }
        
        if (application.getStatus() == ApplicationStatus.ACCEPTED ||
            application.getStatus() == ApplicationStatus.REJECTED) {
            throw new BusinessRuleException("Cannot withdraw application in final status");
        }
        
        ApplicationStatus oldStatus = application.getStatus();
        application.setStatus(ApplicationStatus.WITHDRAWN);
        application.setWithdrawalReason(reason);
        
        application = applicationRepository.save(application);
        
        // Update posting application count
        JobPosting posting = application.getPosting();
        posting.setApplicationCount(Math.max(0, posting.getApplicationCount() - 1));
        jobPostingRepository.save(posting);
        
        recordApplicationHistory(application, oldStatus, ApplicationStatus.WITHDRAWN,
                employeeId, "Withdrawn: " + reason);
        
        log.info("Application {} withdrawn by employee", application.getApplicationCode());
        return mapToApplicationDTO(application);
    }

    // ==================== MOBILITY WISHES ====================

    public MobilityWishDTO createMobilityWish(UUID employeeId, CreateMobilityWishRequest request) {
        // Check for existing active wish
        Optional<MobilityWish> existingWish = wishRepository.findActiveByEmployeeId(employeeId);
        if (existingWish.isPresent()) {
            throw new BusinessRuleException("An active mobility wish already exists. Please update or deactivate it first.");
        }
        
        MobilityWish wish = MobilityWish.builder()
                .employeeId(employeeId)
                .mobilityType(request.getMobilityType())
                .timeHorizon(request.getTimeHorizon())
                .geographicPreferences(request.getGeographicPreferences())
                .functionalPreferences(request.getFunctionalPreferences())
                .targetCareerLadderId(request.getTargetCareerLadderId())
                .targetCareerStepId(request.getTargetCareerStepId())
                .motivation(request.getMotivation())
                .constraints(request.getConstraints())
                .managerAware(request.getManagerAware())
                .active(true)
                .build();
        
        wish = wishRepository.save(wish);
        log.info("Created mobility wish for employee: {}", employeeId);
        return mapToMobilityWishDTO(wish);
    }

    public MobilityWishDTO updateMobilityWish(UUID wishId, UUID employeeId, UpdateMobilityWishRequest request) {
        MobilityWish wish = wishRepository.findById(wishId)
                .orElseThrow(() -> new ResourceNotFoundException("MobilityWish", "id", wishId));
        
        if (!wish.getEmployeeId().equals(employeeId)) {
            throw new BusinessRuleException("You can only update your own mobility wish");
        }
        
        if (request.getMobilityType() != null) wish.setMobilityType(request.getMobilityType());
        if (request.getTimeHorizon() != null) wish.setTimeHorizon(request.getTimeHorizon());
        if (request.getGeographicPreferences() != null) wish.setGeographicPreferences(request.getGeographicPreferences());
        if (request.getFunctionalPreferences() != null) wish.setFunctionalPreferences(request.getFunctionalPreferences());
        if (request.getTargetCareerLadderId() != null) wish.setTargetCareerLadderId(request.getTargetCareerLadderId());
        if (request.getTargetCareerStepId() != null) wish.setTargetCareerStepId(request.getTargetCareerStepId());
        if (request.getMotivation() != null) wish.setMotivation(request.getMotivation());
        if (request.getConstraints() != null) wish.setConstraints(request.getConstraints());
        if (request.getManagerAware() != null) wish.setManagerAware(request.getManagerAware());
        if (request.getActive() != null) wish.setActive(request.getActive());
        
        return mapToMobilityWishDTO(wishRepository.save(wish));
    }

    @Transactional(readOnly = true)
    public MobilityWishDTO getActiveMobilityWish(UUID employeeId) {
        return wishRepository.findActiveByEmployeeId(employeeId)
                .map(this::mapToMobilityWishDTO)
                .orElse(null);
    }

    @Transactional(readOnly = true)
    public List<MobilityWishDTO> getTeamMobilityWishes(UUID managerId) {
        return wishRepository.findByManagerId(managerId).stream()
                .map(this::mapToMobilityWishDTO)
                .collect(Collectors.toList());
    }

    public void deactivateMobilityWish(UUID wishId, UUID employeeId) {
        MobilityWish wish = wishRepository.findById(wishId)
                .orElseThrow(() -> new ResourceNotFoundException("MobilityWish", "id", wishId));
        
        if (!wish.getEmployeeId().equals(employeeId)) {
            throw new BusinessRuleException("You can only deactivate your own mobility wish");
        }
        
        wish.setActive(false);
        wishRepository.save(wish);
        log.info("Deactivated mobility wish: {}", wishId);
    }

    // ==================== MATCHING & RECOMMENDATIONS ====================

    @Transactional(readOnly = true)
    public List<JobPostingMatchDTO> getMatchingPostingsForEmployee(UUID employeeId) {
        // Get active postings
        List<JobPosting> activePostings = jobPostingRepository.findActivePostings(LocalDate.now());
        
        List<JobPostingMatchDTO> matches = new ArrayList<>();
        for (JobPosting posting : activePostings) {
            // Calculate match score based on competencies (simplified - would integrate with competency service)
            double matchScore = calculateEmployeePostingMatch(employeeId, posting);
            if (matchScore >= 50.0) { // Only return postings with >= 50% match
                matches.add(JobPostingMatchDTO.builder()
                        .posting(mapToJobPostingDTO(posting))
                        .matchScore(matchScore)
                        .matchingCompetencies(getMatchingCompetencies(employeeId, posting))
                        .missingCompetencies(getMissingCompetencies(employeeId, posting))
                        .build());
            }
        }
        
        // Sort by match score descending
        matches.sort((a, b) -> Double.compare(b.getMatchScore(), a.getMatchScore()));
        return matches;
    }

    @Transactional(readOnly = true)
    public List<CandidateMatchDTO> getMatchingCandidatesForPosting(UUID postingId) {
        JobPosting posting = jobPostingRepository.findById(postingId)
                .orElseThrow(() -> new ResourceNotFoundException("JobPosting", "id", postingId));
        
        // Get applications for this posting
        List<MobilityApplication> applications = applicationRepository.findByPostingIdOrderByCompetencyMatchScoreDesc(postingId);
        
        return applications.stream()
                .map(app -> CandidateMatchDTO.builder()
                        .application(mapToApplicationDTO(app))
                        .overallScore(calculateOverallCandidateScore(app))
                        .competencyScore(app.getCompetencyMatchScore() != null ? app.getCompetencyMatchScore().doubleValue() : 0.0)
                        .experienceMatchPercent(app.getExperienceMatchScore() != null ? app.getExperienceMatchScore() : 0)
                        .recommendation(generateRecommendation(app))
                        .build())
                .collect(Collectors.toList());
    }

    // ==================== DASHBOARDS ====================

    @Transactional(readOnly = true)
    public EmployeeMobilityDashboardDTO getEmployeeMobilityDashboard(UUID employeeId) {
        List<MobilityApplication> applications = applicationRepository.findByEmployeeId(employeeId);
        MobilityWish activeWish = wishRepository.findActiveByEmployeeId(employeeId).orElse(null);
        List<JobPostingMatchDTO> recommendedPostings = getMatchingPostingsForEmployee(employeeId);
        
        long activeApplications = applications.stream()
                .filter(a -> !isTerminalStatus(a.getStatus()))
                .count();
        
        long acceptedApplications = applications.stream()
                .filter(a -> a.getStatus() == ApplicationStatus.ACCEPTED)
                .count();
        
        return EmployeeMobilityDashboardDTO.builder()
                .employeeId(employeeId)
                .totalApplications(applications.size())
                .activeApplications((int) activeApplications)
                .acceptedApplications((int) acceptedApplications)
                .activeMobilityWish(activeWish != null ? mapToMobilityWishDTO(activeWish) : null)
                .recentApplications(applications.stream()
                        .sorted((a, b) -> b.getAppliedAt().compareTo(a.getAppliedAt()))
                        .limit(5)
                        .map(this::mapToApplicationDTO)
                        .collect(Collectors.toList()))
                .recommendedPostings(recommendedPostings.stream().limit(5).collect(Collectors.toList()))
                .build();
    }

    @Transactional(readOnly = true)
    public HiringManagerDashboardDTO getHiringManagerDashboard(UUID managerId) {
        List<JobPosting> postings = jobPostingRepository.findByHiringManagerId(managerId);
        List<MobilityApplication> pendingApprovals = applicationRepository.findPendingManagerApprovals(managerId);
        
        int openPostings = (int) postings.stream()
                .filter(p -> p.getStatus() == PostingStatus.PUBLISHED)
                .count();
        
        int totalApplications = postings.stream()
                .mapToInt(JobPosting::getApplicationCount)
                .sum();
        
        int positionsFilled = postings.stream()
                .mapToInt(JobPosting::getPositionsFilled)
                .sum();
        
        return HiringManagerDashboardDTO.builder()
                .managerId(managerId)
                .totalPostings(postings.size())
                .openPostings(openPostings)
                .totalApplications(totalApplications)
                .positionsFilled(positionsFilled)
                .pendingApprovals(pendingApprovals.size())
                .postings(postings.stream()
                        .map(this::mapToJobPostingDTO)
                        .collect(Collectors.toList()))
                .pendingApprovalApplications(pendingApprovals.stream()
                        .map(this::mapToApplicationDTO)
                        .collect(Collectors.toList()))
                .build();
    }

    @Transactional(readOnly = true)
    public HRMobilityDashboardDTO getHRMobilityDashboard() {
        List<JobPosting> allPostings = jobPostingRepository.findAll();
        List<MobilityApplication> allApplications = applicationRepository.findAll();
        List<MobilityWish> activeWishes = wishRepository.findAllActive();
        
        int openPostings = (int) allPostings.stream()
                .filter(p -> p.getStatus() == PostingStatus.PUBLISHED)
                .count();
        
        int pendingApplications = (int) allApplications.stream()
                .filter(a -> a.getStatus() == ApplicationStatus.UNDER_REVIEW ||
                             a.getStatus() == ApplicationStatus.HR_REVIEW)
                .count();
        
        // Calculate average time to fill
        double avgTimeToFill = allPostings.stream()
                .filter(p -> p.getStatus() == PostingStatus.FILLED)
                .mapToLong(p -> {
                    if (p.getPublicationDate() != null && p.getClosingDate() != null) {
                        return java.time.temporal.ChronoUnit.DAYS.between(p.getPublicationDate(), p.getClosingDate());
                    }
                    return 0;
                })
                .average()
                .orElse(0.0);
        
        // Applications by status
        Map<String, Long> applicationsByStatus = allApplications.stream()
                .collect(Collectors.groupingBy(a -> a.getStatus().name(), Collectors.counting()));
        
        // Postings by department
        Map<String, Long> postingsByDepartment = allPostings.stream()
                .filter(p -> p.getDepartmentId() != null)
                .collect(Collectors.groupingBy(p -> p.getDepartmentId().toString(), Collectors.counting()));
        
        return HRMobilityDashboardDTO.builder()
                .totalOpenPostings(openPostings)
                .totalApplications(allApplications.size())
                .pendingApplications(pendingApplications)
                .activeWishes(activeWishes.size())
                .averageTimeToFill(avgTimeToFill)
                .applicationsByStatus(applicationsByStatus)
                .postingsByDepartment(postingsByDepartment)
                .recentApplications(allApplications.stream()
                        .sorted((a, b) -> b.getAppliedAt().compareTo(a.getAppliedAt()))
                        .limit(10)
                        .map(this::mapToApplicationDTO)
                        .collect(Collectors.toList()))
                .build();
    }

    // ==================== PRIVATE HELPER METHODS ====================

    private String generatePostingCode(UUID departmentId) {
        String prefix = "JOB";
        String year = String.valueOf(Year.now().getValue()).substring(2);
        long count = jobPostingRepository.count() + 1;
        return String.format("%s-%s-%04d", prefix, year, count);
    }

    private String generateApplicationCode(String postingCode) {
        long count = applicationRepository.count() + 1;
        return String.format("APP-%s-%04d", postingCode.replace("JOB-", ""), count);
    }

    private void calculateCompetencyMatch(MobilityApplication application, JobPosting posting) {
        List<PostingCompetency> requiredCompetencies = postingCompetencyRepository.findByPostingId(posting.getId());
        
        if (requiredCompetencies.isEmpty()) {
            application.setCompetencyMatchScore(100);
            applicationRepository.save(application);
            return;
        }
        
        double totalWeight = 0;
        double weightedScore = 0;
        
        for (PostingCompetency required : requiredCompetencies) {
            // In real implementation, would fetch employee's competency level from competency service
            int employeeLevel = 3; // Placeholder
            int requiredLevel = required.getRequiredLevel();
            double weight = required.getWeight() != null ? required.getWeight() : 1.0;
            
            double matchPercentage = Math.min(100, (employeeLevel * 100.0) / requiredLevel);
            int gap = requiredLevel - employeeLevel;
            
            ApplicationCompetencyMatch match = ApplicationCompetencyMatch.builder()
                    .application(application)
                    .competencyId(required.getCompetencyId())
                    .requiredLevel(requiredLevel)
                    .employeeLevel(employeeLevel)
                    .gap(gap)
                    .matchPercentage((int) matchPercentage)
                    .build();
            competencyMatchRepository.save(match);
            
            totalWeight += weight;
            weightedScore += matchPercentage * weight;
        }
        
        double overallScore = totalWeight > 0 ? weightedScore / totalWeight : 0;
        application.setCompetencyMatchScore((int) overallScore);
        applicationRepository.save(application);
    }

    private void validateStatusTransition(ApplicationStatus from, ApplicationStatus to) {
        // Define valid transitions
        Map<ApplicationStatus, Set<ApplicationStatus>> validTransitions = Map.of(
                ApplicationStatus.SUBMITTED, Set.of(
                        ApplicationStatus.UNDER_REVIEW,
                        ApplicationStatus.MANAGER_APPROVAL,
                        ApplicationStatus.WITHDRAWN,
                        ApplicationStatus.REJECTED),
                ApplicationStatus.UNDER_REVIEW, Set.of(
                        ApplicationStatus.HR_REVIEW,
                        ApplicationStatus.REJECTED,
                        ApplicationStatus.WITHDRAWN),
                ApplicationStatus.HR_REVIEW, Set.of(
                        ApplicationStatus.INTERVIEW_SCHEDULED,
                        ApplicationStatus.REJECTED),
                ApplicationStatus.INTERVIEW_SCHEDULED, Set.of(
                        ApplicationStatus.INTERVIEWED,
                        ApplicationStatus.WITHDRAWN),
                ApplicationStatus.INTERVIEWED, Set.of(
                        ApplicationStatus.OFFER_PENDING,
                        ApplicationStatus.REJECTED),
                ApplicationStatus.OFFER_PENDING, Set.of(
                        ApplicationStatus.OFFER_SENT,
                        ApplicationStatus.REJECTED),
                ApplicationStatus.OFFER_SENT, Set.of(
                        ApplicationStatus.ACCEPTED,
                        ApplicationStatus.REJECTED)
        );
        
        Set<ApplicationStatus> allowed = validTransitions.getOrDefault(from, Set.of());
        if (!allowed.contains(to)) {
            throw new BusinessRuleException(String.format("Invalid status transition from %s to %s", from, to));
        }
    }

    private void recordApplicationHistory(MobilityApplication application, 
                                          ApplicationStatus fromStatus,
                                          ApplicationStatus toStatus,
                                          UUID changedBy, String comment) {
        ApplicationHistory history = ApplicationHistory.builder()
                .application(application)
                .previousStatus(fromStatus)
                .newStatus(toStatus)
                .changedBy(changedBy)
                .changedAt(LocalDateTime.now())
                .comment(comment)
                .build();
        historyRepository.save(history);
    }

    private boolean isTerminalStatus(ApplicationStatus status) {
        return status == ApplicationStatus.ACCEPTED ||
               status == ApplicationStatus.REJECTED ||
               status == ApplicationStatus.WITHDRAWN ||
               status == ApplicationStatus.CANCELLED;
    }

    private double calculateEmployeePostingMatch(UUID employeeId, JobPosting posting) {
        // Simplified matching - in real implementation would use competency service
        List<PostingCompetency> required = postingCompetencyRepository.findByPostingId(posting.getId());
        if (required.isEmpty()) return 100.0;
        
        // Placeholder calculation
        return 70.0 + Math.random() * 25;
    }

    private List<String> getMatchingCompetencies(UUID employeeId, JobPosting posting) {
        // Placeholder - would integrate with competency service
        return List.of("Java", "Spring Boot", "SQL");
    }

    private List<String> getMissingCompetencies(UUID employeeId, JobPosting posting) {
        // Placeholder - would integrate with competency service
        return List.of("Kubernetes");
    }

    private double calculateOverallCandidateScore(MobilityApplication application) {
        double competencyWeight = 0.6;
        double experienceWeight = 0.4;
        
        double competencyScore = application.getCompetencyMatchScore() != null ? application.getCompetencyMatchScore() : 0;
        double experienceScore = application.getExperienceMatchScore() != null ? application.getExperienceMatchScore() : 0;
        
        return (competencyScore * competencyWeight) + (experienceScore * experienceWeight);
    }

    private String generateRecommendation(MobilityApplication application) {
        double score = calculateOverallCandidateScore(application);
        if (score >= 85) return "HIGHLY_RECOMMENDED";
        if (score >= 70) return "RECOMMENDED";
        if (score >= 55) return "CONSIDER";
        return "NOT_RECOMMENDED";
    }

    // ==================== DTO MAPPERS ====================

    private JobPostingDTO mapToJobPostingDTO(JobPosting posting) {
        List<PostingCompetencyDTO> competencies = postingCompetencyRepository.findByPostingId(posting.getId()).stream()
                .map(c -> PostingCompetencyDTO.builder()
                        .id(c.getId())
                        .competencyId(c.getCompetencyId())
                        .requiredLevel(c.getRequiredLevel())
                        .mandatory(c.getMandatory())
                        .weight(c.getWeight())
                        .build())
                .collect(Collectors.toList());
        
        return JobPostingDTO.builder()
                .id(posting.getId())
                .postingCode(posting.getPostingCode())
                .title(posting.getTitle())
                .description(posting.getDescription())
                .departmentId(posting.getDepartmentId())
                .locationId(posting.getLocationId())
                .hiringManagerId(posting.getHiringManagerId())
                .postingType(posting.getPostingType())
                .employmentType(posting.getEmploymentType())
                .targetPositionId(posting.getCareerStepId())
                .salaryMin(posting.getSalaryRangeMin())
                .salaryMax(posting.getSalaryRangeMax())
                .salaryCurrency(posting.getCurrency())
                .publicationDate(posting.getPublicationDate())
                .closingDate(posting.getClosingDate())
                .positionsAvailable(posting.getPositionsAvailable())
                .positionsFilled(posting.getPositionsFilled())
                .remoteEligible(posting.getRemoteEligible())
                .remoteDetails(posting.getRemotePercentage() != null ? posting.getRemotePercentage() + "% remote" : null)
                .status(posting.getStatus())
                .applicationCount(posting.getApplicationCount())
                .requiredCompetencies(competencies)
                .createdAt(posting.getCreatedAt())
                .updatedAt(posting.getUpdatedAt())
                .build();
    }

    private ApplicationDTO mapToApplicationDTO(MobilityApplication application) {
        List<CompetencyMatchDTO> competencyMatches = competencyMatchRepository
                .findByApplicationId(application.getId()).stream()
                .map(m -> CompetencyMatchDTO.builder()
                        .competencyId(m.getCompetencyId())
                        .competencyName(m.getCompetencyName())
                        .requiredLevel(m.getRequiredLevel())
                        .employeeLevel(m.getEmployeeLevel())
                        .gap(m.getGap() != null ? String.valueOf(m.getGap()) : null)
                        .matchScore(m.getMatchPercentage())
                        .isMet(m.getEmployeeLevel() != null && m.getRequiredLevel() != null && m.getEmployeeLevel() >= m.getRequiredLevel())
                        .build())
                .collect(Collectors.toList());
        
        List<ApplicationHistoryDTO> history = historyRepository
                .findByApplicationIdOrderByChangedAtDesc(application.getId()).stream()
                .map(h -> ApplicationHistoryDTO.builder()
                        .fromStatus(h.getFromStatus())
                        .toStatus(h.getToStatus())
                        .changedByName(h.getChangedBy() != null ? h.getChangedBy().toString() : null)
                        .changedAt(h.getChangedAt())
                        .comments(h.getComment())
                        .build())
                .collect(Collectors.toList());
        
        return ApplicationDTO.builder()
                .id(application.getId())
                .applicationCode(application.getApplicationCode())
                .postingId(application.getPosting().getId())
                .postingTitle(application.getPosting().getTitle())
                .employeeId(application.getEmployeeId())
                .motivationLetter(application.getMotivationLetter())
                .resumeUrl(application.getResumeUrl())
                .status(application.getStatus().name())
                .managerApprovalStatus(application.getManagerApprovalStatus().name())
                .managerApprovalDate(application.getManagerApprovalDate())
                .managerComment(application.getManagerComment())
                .submissionDate(application.getAppliedAt())
                .competencyMatchScore(application.getCompetencyMatchScore())
                .experienceMatchScore(application.getExperienceMatchScore())
                .interviewDate(application.getInterviewDate())
                .interviewResult(application.getInterviewResult() != null ? application.getInterviewResult().name() : null)
                .interviewFeedback(application.getInterviewFeedback())
                .offerSentDate(application.getOfferSentDate())
                .offerAccepted(application.getOfferAccepted())
                .startDate(application.getProposedStartDate())
                .rejectionReason(application.getRejectionReason())
                .competencyMatches(competencyMatches)
                .history(history)
                .build();
    }

    private MobilityWishDTO mapToMobilityWishDTO(MobilityWish wish) {
        return MobilityWishDTO.builder()
                .id(wish.getId())
                .employeeId(wish.getEmployeeId())
                .mobilityType(wish.getMobilityType())
                .timeHorizon(wish.getTimeHorizon())
                .geographicPreferences(wish.getGeographicPreferences())
                .functionalPreferences(wish.getFunctionalPreferences())
                .targetCareerLadderId(wish.getTargetCareerLadderId())
                .targetStepId(wish.getTargetCareerStepId())
                .motivations(wish.getMotivation())
                .constraints(wish.getConstraints())
                .managerAware(wish.getManagerAware())
                .active(wish.getActive())
                .createdAt(wish.getCreatedAt())
                .updatedAt(wish.getUpdatedAt())
                .build();
    }
}
