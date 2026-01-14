package com.epm.competency.service;

import com.epm.common.dto.PageDTO;
import com.epm.common.entity.Competency;
import com.epm.common.entity.CompetencyCategory;
import com.epm.common.entity.CompetencyDomain;
import com.epm.common.entity.CompetencyLevel;
import com.epm.common.exception.DuplicateResourceException;
import com.epm.common.exception.ResourceNotFoundException;
import com.epm.competency.dto.*;
import com.epm.competency.entity.*;
import com.epm.competency.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class CompetencyService {
    
    private final CompetencyCategoryRepository categoryRepository;
    private final CompetencyDomainRepository domainRepository;
    private final CompetencyRepository competencyRepository;
    private final CompetencyLevelRepository levelRepository;
    private final TagCompetencyMappingRepository tagMappingRepository;
    private final OdooTimesheetRepository timesheetRepository;
    
    // ============= Categories =============
    
    @Cacheable(value = "categories", key = "'all'")
    public List<CompetencyCategoryDTO> getAllCategories() {
        return categoryRepository.findAllByOrderByDisplayOrderAsc().stream()
                .map(this::toCategoryDTO)
                .collect(Collectors.toList());
    }
    
    public CompetencyCategoryDTO getCategoryById(UUID id) {
        return categoryRepository.findById(id)
                .map(this::toCategoryDTO)
                .orElseThrow(() -> new ResourceNotFoundException("Category", "id", id));
    }
    
    @Transactional
    @CacheEvict(value = "categories", allEntries = true)
    public CompetencyCategoryDTO createCategory(CreateCategoryRequest request) {
        if (categoryRepository.existsByCode(request.getCode())) {
            throw new DuplicateResourceException("Category", "code", request.getCode());
        }
        
        CompetencyCategory category = CompetencyCategory.builder()
                .code(request.getCode())
                .name(request.getName())
                .description(request.getDescription())
                .color(request.getColor())
                .displayOrder(request.getDisplayOrder() != null ? request.getDisplayOrder() : 0)
                .build();
        
        return toCategoryDTO(categoryRepository.save(category));
    }
    
    @Transactional
    @CacheEvict(value = "categories", allEntries = true)
    public CompetencyCategoryDTO updateCategory(UUID id, CreateCategoryRequest request) {
        CompetencyCategory category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category", "id", id));
        
        if (!category.getCode().equals(request.getCode()) && 
            categoryRepository.existsByCode(request.getCode())) {
            throw new DuplicateResourceException("Category", "code", request.getCode());
        }
        
        category.setCode(request.getCode());
        category.setName(request.getName());
        category.setDescription(request.getDescription());
        category.setColor(request.getColor());
        category.setDisplayOrder(request.getDisplayOrder());
        
        return toCategoryDTO(categoryRepository.save(category));
    }
    
    // ============= Domains =============

    @Cacheable(value = "domains", key = "'all'")
    public List<CompetencyDomainDTO> getAllDomains() {
        return domainRepository.findAll().stream()
                .map(this::toDomainDTO)
                .collect(Collectors.toList());
    }

    @Cacheable(value = "domains", key = "#categoryId")
    public List<CompetencyDomainDTO> getDomainsByCategory(UUID categoryId) {
        return domainRepository.findByCategoryIdOrderByDisplayOrderAsc(categoryId).stream()
                .map(this::toDomainDTO)
                .collect(Collectors.toList());
    }
    
    public CompetencyDomainDTO getDomainById(UUID id) {
        return domainRepository.findById(id)
                .map(this::toDomainDTO)
                .orElseThrow(() -> new ResourceNotFoundException("Domain", "id", id));
    }
    
    @Transactional
    @CacheEvict(value = {"domains", "competencyTree"}, allEntries = true)
    public CompetencyDomainDTO createDomain(CreateDomainRequest request) {
        if (domainRepository.existsByCode(request.getCode())) {
            throw new DuplicateResourceException("Domain", "code", request.getCode());
        }
        
        CompetencyCategory category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category", "id", request.getCategoryId()));
        
        CompetencyDomain parentDomain = null;
        if (request.getParentDomainId() != null) {
            parentDomain = domainRepository.findById(request.getParentDomainId())
                    .orElseThrow(() -> new ResourceNotFoundException("ParentDomain", "id", request.getParentDomainId()));
        }
        
        CompetencyDomain domain = CompetencyDomain.builder()
                .code(request.getCode())
                .name(request.getName())
                .description(request.getDescription())
                .category(category)
                .parent(parentDomain)
                .displayOrder(request.getDisplayOrder() != null ? request.getDisplayOrder() : 0)
                .build();
        
        return toDomainDTO(domainRepository.save(domain));
    }
    
    // ============= Competencies =============
    
    @Cacheable(value = "competencies", key = "#id")
    public CompetencyDetailDTO getCompetencyById(UUID id) {
        Competency competency = competencyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Competency", "id", id));
        return toDetailDTO(competency);
    }
    
    public PageDTO<CompetencyDetailDTO> searchCompetencies(CompetencySearchRequest request) {
        Sort sort = request.getSortDirection().equalsIgnoreCase("DESC") 
                ? Sort.by(request.getSortBy()).descending() 
                : Sort.by(request.getSortBy()).ascending();
        PageRequest pageRequest = PageRequest.of(request.getPage(), request.getSize(), sort);
        
        Specification<Competency> spec = buildSpecification(request);
        Page<Competency> page = competencyRepository.findAll(spec, pageRequest);
        
        return PageDTO.<CompetencyDetailDTO>builder()
                .content(page.getContent().stream().map(this::toDetailDTO).collect(Collectors.toList()))
                .page(page.getNumber())
                .size(page.getSize())
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .build();
    }
    
    @Transactional
    @CacheEvict(value = {"competencies", "competencyTree"}, allEntries = true)
    public CompetencyDetailDTO createCompetency(CreateCompetencyRequest request) {
        if (competencyRepository.existsByCode(request.getCode())) {
            throw new DuplicateResourceException("Competency", "code", request.getCode());
        }
        
        CompetencyDomain domain = domainRepository.findById(request.getDomainId())
                .orElseThrow(() -> new ResourceNotFoundException("Domain", "id", request.getDomainId()));
        
        Competency competency = Competency.builder()
                .code(request.getCode())
                .name(request.getName())
                .description(request.getDescription())
                .domain(domain)
                .maxLevel(request.getMaxLevel() != null ? request.getMaxLevel() : 5)
                .isCritical(request.getIsCritical() != null ? request.getIsCritical() : false)
                .isActive(true)
                .build();
        
        competency = competencyRepository.save(competency);
        
        // Create default levels if not provided
        if (request.getLevels() != null && !request.getLevels().isEmpty()) {
            for (CreateLevelRequest levelReq : request.getLevels()) {
                createLevel(competency, levelReq);
            }
        } else {
            createDefaultLevels(competency);
        }
        
        return toDetailDTO(competency);
    }
    
    @Transactional
    @CacheEvict(value = {"competencies", "competencyTree"}, allEntries = true)
    public CompetencyDetailDTO updateCompetency(UUID id, UpdateCompetencyRequest request) {
        Competency competency = competencyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Competency", "id", id));
        
        if (request.getName() != null) competency.setName(request.getName());
        if (request.getDescription() != null) competency.setDescription(request.getDescription());
        if (request.getMaxLevel() != null) competency.setMaxLevel(request.getMaxLevel());
        if (request.getIsCritical() != null) competency.setIsCritical(request.getIsCritical());
        if (request.getIsActive() != null) competency.setIsActive(request.getIsActive());
        
        if (request.getDomainId() != null && !request.getDomainId().equals(competency.getDomain().getId())) {
            CompetencyDomain domain = domainRepository.findById(request.getDomainId())
                    .orElseThrow(() -> new ResourceNotFoundException("Domain", "id", request.getDomainId()));
            competency.setDomain(domain);
        }
        
        return toDetailDTO(competencyRepository.save(competency));
    }
    
    @Transactional
    @CacheEvict(value = {"competencies", "competencyTree"}, allEntries = true)
    public void deleteCompetency(UUID id) {
        Competency competency = competencyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Competency", "id", id));
        competency.setIsActive(false);
        competencyRepository.save(competency);
    }
    
    // ============= Competency Tree =============
    
    @Cacheable(value = "competencyTree", key = "'full'")
    public CompetencyTreeDTO getCompetencyTree() {
        List<CompetencyCategory> categories = categoryRepository.findAllByOrderByDisplayOrderAsc();
        List<CategoryTreeNode> nodes = categories.stream()
                .map(this::toCategoryTreeNode)
                .collect(Collectors.toList());
        
        int total = nodes.stream()
                .mapToInt(CategoryTreeNode::getCompetencyCount)
                .sum();
        
        return CompetencyTreeDTO.builder()
                .categories(nodes)
                .totalCompetencies(total)
                .build();
    }
    
    // ============= HHI Analysis =============
    
    public HHIAnalysisDTO calculateHHI(UUID competencyId, LocalDate fromDate) {
        Competency competency = competencyRepository.findById(competencyId)
                .orElseThrow(() -> new ResourceNotFoundException("Competency", "id", competencyId));
        
        List<Object[]> hoursByEmployee = timesheetRepository.sumHoursByCompetencyGroupByEmployee(
                competencyId, fromDate != null ? fromDate : LocalDate.now().minusMonths(12));
        
        if (hoursByEmployee.isEmpty()) {
            return HHIAnalysisDTO.builder()
                    .competencyId(competencyId)
                    .competencyName(competency.getName())
                    .hhiIndex(BigDecimal.ONE)
                    .riskLevel("CRITICAL")
                    .holderCount(0)
                    .totalHours(BigDecimal.ZERO)
                    .topContributors(Collections.emptyList())
                    .analysisDate(LocalDate.now())
                    .build();
        }
        
        BigDecimal totalHours = hoursByEmployee.stream()
                .map(arr -> (BigDecimal) arr[1])
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        BigDecimal hhi = BigDecimal.ZERO;
        List<HHIContributorDTO> contributors = new ArrayList<>();
        
        for (Object[] row : hoursByEmployee) {
            UUID empId = (UUID) row[0];
            BigDecimal hours = (BigDecimal) row[1];
            BigDecimal share = hours.divide(totalHours, 6, RoundingMode.HALF_UP);
            hhi = hhi.add(share.multiply(share));
            
            contributors.add(HHIContributorDTO.builder()
                    .employeeId(empId)
                    .hours(hours)
                    .sharePercent(share.multiply(BigDecimal.valueOf(100)))
                    .build());
        }
        
        contributors.sort(Comparator.comparing(HHIContributorDTO::getHours).reversed());
        
        String riskLevel = determineRiskLevel(hhi);
        
        return HHIAnalysisDTO.builder()
                .competencyId(competencyId)
                .competencyName(competency.getName())
                .hhiIndex(hhi.setScale(4, RoundingMode.HALF_UP))
                .riskLevel(riskLevel)
                .holderCount(hoursByEmployee.size())
                .totalHours(totalHours)
                .topContributors(contributors.stream().limit(5).collect(Collectors.toList()))
                .analysisDate(LocalDate.now())
                .build();
    }
    
    public List<HHIAnalysisDTO> batchHHIAnalysis(HHIBatchAnalysisRequest request) {
        List<Competency> competencies;
        
        if (request.getDomainId() != null) {
            competencies = competencyRepository.findByDomainIdAndIsActiveTrue(request.getDomainId());
        } else if (request.getCategoryId() != null) {
            competencies = competencyRepository.findActiveByCategoryId(request.getCategoryId());
        } else {
            competencies = competencyRepository.findCriticalCompetencies();
        }
        
        LocalDate fromDate = request.getFromDate() != null ? request.getFromDate() : LocalDate.now().minusMonths(12);
        
        return competencies.stream()
                .map(c -> calculateHHI(c.getId(), fromDate))
                .sorted(Comparator.comparing(HHIAnalysisDTO::getHhiIndex).reversed())
                .collect(Collectors.toList());
    }
    
    // ============= Tag Mappings =============
    
    public List<TagMappingDTO> getMappingsByCompetency(UUID competencyId) {
        return tagMappingRepository.findByCompetencyId(competencyId).stream()
                .map(this::toTagMappingDTO)
                .collect(Collectors.toList());
    }
    
    public List<TagMappingDTO> getUnvalidatedMappings() {
        return tagMappingRepository.findUnvalidatedMappings().stream()
                .map(this::toTagMappingDTO)
                .collect(Collectors.toList());
    }
    
    @Transactional
    public TagMappingDTO createTagMapping(CreateTagMappingRequest request) {
        if (tagMappingRepository.existsByOdooTagId(request.getOdooTagId())) {
            throw new DuplicateResourceException("TagMapping", "odooTagId", request.getOdooTagId());
        }
        
        Competency competency = competencyRepository.findById(request.getCompetencyId())
                .orElseThrow(() -> new ResourceNotFoundException("Competency", "id", request.getCompetencyId()));
        
        TagCompetencyMapping mapping = TagCompetencyMapping.builder()
                .odooTagId(request.getOdooTagId())
                .odooTagName(request.getOdooTagName())
                .competency(competency)
                .confidenceScore(request.getConfidenceScore())
                .isAutoMapped(request.getIsAutoMapped() != null ? request.getIsAutoMapped() : false)
                .build();
        
        return toTagMappingDTO(tagMappingRepository.save(mapping));
    }
    
    @Transactional
    public TagMappingDTO validateMapping(UUID mappingId, UUID validatorId, UUID newCompetencyId) {
        TagCompetencyMapping mapping = tagMappingRepository.findById(mappingId)
                .orElseThrow(() -> new ResourceNotFoundException("TagMapping", "id", mappingId));
        
        if (newCompetencyId != null && !newCompetencyId.equals(mapping.getCompetency().getId())) {
            Competency competency = competencyRepository.findById(newCompetencyId)
                    .orElseThrow(() -> new ResourceNotFoundException("Competency", "id", newCompetencyId));
            mapping.setCompetency(competency);
        }
        
        mapping.setValidatedAt(LocalDateTime.now());
        
        return toTagMappingDTO(tagMappingRepository.save(mapping));
    }
    
    // ============= Private Helper Methods =============
    
    private void createDefaultLevels(Competency competency) {
        String[] levelNames = {"Débutant", "Intermédiaire", "Confirmé", "Avancé", "Expert"};
        for (int i = 1; i <= competency.getMaxLevel(); i++) {
            CompetencyLevel level = CompetencyLevel.builder()
                    .competency(competency)
                    .level(i)
                    .label(levelNames[i - 1])
                    .build();
            levelRepository.save(level);
        }
    }

    private void createLevel(Competency competency, CreateLevelRequest request) {
        CompetencyLevel level = CompetencyLevel.builder()
                .competency(competency)
                .level(request.getLevel())
                .label(request.getName())
                .description(request.getDescription())
                .build();
        levelRepository.save(level);
    }
    
    private String determineRiskLevel(BigDecimal hhi) {
        if (hhi.compareTo(new BigDecimal("0.70")) >= 0) return "CRITICAL";
        if (hhi.compareTo(new BigDecimal("0.50")) >= 0) return "HIGH";
        if (hhi.compareTo(new BigDecimal("0.25")) >= 0) return "MEDIUM";
        return "LOW";
    }
    
    private Specification<Competency> buildSpecification(CompetencySearchRequest request) {
        return (root, query, cb) -> {
            List<jakarta.persistence.criteria.Predicate> predicates = new ArrayList<>();
            
            if (request.getQuery() != null && !request.getQuery().isBlank()) {
                String pattern = "%" + request.getQuery().toLowerCase() + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("name")), pattern),
                        cb.like(cb.lower(root.get("code")), pattern),
                        cb.like(cb.lower(root.get("description")), pattern)
                ));
            }
            
            if (request.getCategoryId() != null) {
                predicates.add(cb.equal(root.get("domain").get("category").get("id"), request.getCategoryId()));
            }
            
            if (request.getDomainId() != null) {
                predicates.add(cb.equal(root.get("domain").get("id"), request.getDomainId()));
            }
            
            if (Boolean.TRUE.equals(request.getCriticalOnly())) {
                predicates.add(cb.isTrue(root.get("isCritical")));
            }
            
            if (Boolean.TRUE.equals(request.getActiveOnly())) {
                predicates.add(cb.isTrue(root.get("isActive")));
            }
            
            return cb.and(predicates.toArray(new jakarta.persistence.criteria.Predicate[0]));
        };
    }
    
    // ============= Mapping Methods =============
    
    private CompetencyCategoryDTO toCategoryDTO(CompetencyCategory category) {
        return CompetencyCategoryDTO.builder()
                .id(category.getId())
                .code(category.getCode())
                .name(category.getName())
                .description(category.getDescription())
                .color(category.getColor())
                .displayOrder(category.getDisplayOrder())
                .build();
    }
    
    private CompetencyDomainDTO toDomainDTO(CompetencyDomain domain) {
        return CompetencyDomainDTO.builder()
                .id(domain.getId())
                .code(domain.getCode())
                .name(domain.getName())
                .description(domain.getDescription())
                .categoryId(domain.getCategory().getId())
                .categoryName(domain.getCategory().getName())
                .parentDomainId(domain.getParentDomain() != null ? domain.getParentDomain().getId() : null)
                .displayOrder(domain.getDisplayOrder())
                .build();
    }
    
    private CompetencyDetailDTO toDetailDTO(Competency competency) {
        List<CompetencyLevelDTO> levels = levelRepository
                .findByCompetencyIdOrderByLevelAsc(competency.getId())
                .stream()
                .map(this::toLevelDTO)
                .collect(Collectors.toList());
        
        return CompetencyDetailDTO.builder()
                .id(competency.getId())
                .code(competency.getCode())
                .name(competency.getName())
                .description(competency.getDescription())
                .domainId(competency.getDomain().getId())
                .domainName(competency.getDomain().getName())
                .categoryName(competency.getDomain().getCategory().getName())
                .maxLevel(competency.getMaxLevel())
                .isCritical(competency.getIsCritical())
                .isActive(competency.getIsActive())
                .levels(levels)
                .createdAt(competency.getCreatedAt())
                .updatedAt(competency.getUpdatedAt())
                .build();
    }
    
    private CompetencyLevelDTO toLevelDTO(CompetencyLevel level) {
        return CompetencyLevelDTO.builder()
                .id(level.getId())
                .level(level.getLevel())
                .name(level.getLabel())
                .description(level.getDescription())
                .build();
    }
    
    private TagMappingDTO toTagMappingDTO(TagCompetencyMapping mapping) {
        return TagMappingDTO.builder()
                .id(mapping.getId())
                .odooTagId(mapping.getOdooTagId())
                .odooTagName(mapping.getOdooTagName())
                .competencyId(mapping.getCompetency().getId())
                .competencyName(mapping.getCompetency().getName())
                .confidenceScore(mapping.getConfidenceScore())
                .isAutoMapped(mapping.getIsAutoMapped())
                .isValidated(mapping.getValidatedAt() != null)
                .validatedAt(mapping.getValidatedAt())
                .build();
    }
    
    private CategoryTreeNode toCategoryTreeNode(CompetencyCategory category) {
        List<CompetencyDomain> domains = domainRepository.findByCategoryIdOrderByDisplayOrderAsc(category.getId());
        List<DomainTreeNode> domainNodes = domains.stream()
                .filter(d -> d.getParentDomain() == null)
                .map(this::toDomainTreeNode)
                .collect(Collectors.toList());
        
        int count = domainNodes.stream()
                .mapToInt(DomainTreeNode::getCompetencyCount)
                .sum();
        
        return CategoryTreeNode.builder()
                .id(category.getId())
                .code(category.getCode())
                .name(category.getName())
                .color(category.getColor())
                .competencyCount(count)
                .domains(domainNodes)
                .build();
    }
    
    private DomainTreeNode toDomainTreeNode(CompetencyDomain domain) {
        List<Competency> competencies = competencyRepository.findByDomainIdAndIsActiveTrue(domain.getId());
        List<CompetencyTreeLeaf> leaves = competencies.stream()
                .map(c -> CompetencyTreeLeaf.builder()
                        .id(c.getId())
                        .code(c.getCode())
                        .name(c.getName())
                        .isCritical(c.getIsCritical())
                        .maxLevel(c.getMaxLevel())
                        .build())
                .collect(Collectors.toList());
        
        List<CompetencyDomain> subDomains = domainRepository.findByParentDomainId(domain.getId());
        List<DomainTreeNode> subNodes = subDomains.stream()
                .map(this::toDomainTreeNode)
                .collect(Collectors.toList());
        
        int count = leaves.size() + subNodes.stream()
                .mapToInt(DomainTreeNode::getCompetencyCount)
                .sum();
        
        return DomainTreeNode.builder()
                .id(domain.getId())
                .code(domain.getCode())
                .name(domain.getName())
                .competencyCount(count)
                .competencies(leaves)
                .subDomains(subNodes)
                .build();
    }
}
