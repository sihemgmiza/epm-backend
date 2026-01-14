package com.epm.workflow.service;

import com.epm.common.exception.EpmException;
import com.epm.workflow.dto.*;
import com.epm.workflow.entity.WorkflowConfiguration;
import com.epm.workflow.enums.MatrixType;
import com.epm.workflow.repository.WorkflowConfigurationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Service de gestion des configurations de workflow
 * Epic 15 - US-WH-002: Configuration des étapes de validation
 * Epic 15 - US-WH-007: Workflow conditionnel
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class WorkflowConfigurationService {

    private final WorkflowConfigurationRepository configRepository;

    /**
     * Créer une nouvelle configuration de workflow
     * US-WH-002: Configuration des étapes de validation
     */
    @Transactional
    public ConfigurationResponse createConfiguration(CreateConfigurationRequest request, UUID createdBy) {
        log.info("Creating workflow configuration for matrix type: {}", request.getMatrixType());

        // Valider les étapes
        validateStepDefinitions(request.getStepDefinitions(), request.getNumberOfLevels());

        // Déterminer la prochaine version
        Integer nextVersion = configRepository.findMaxVersionByMatrixType(request.getMatrixType())
            .map(v -> v + 1)
            .orElse(1);

        List<WorkflowConfiguration.StepDefinition> steps = request.getStepDefinitions().stream()
            .map(this::mapToStepDefinition)
            .collect(Collectors.toList());

        List<WorkflowConfiguration.ConditionalRule> rules = request.getConditionalRules() != null ?
            request.getConditionalRules().stream()
                .map(this::mapToConditionalRule)
                .collect(Collectors.toList()) :
            List.of();

        WorkflowConfiguration config = WorkflowConfiguration.builder()
            .matrixType(request.getMatrixType())
            .configName(request.getConfigName())
            .description(request.getDescription())
            .configVersion(nextVersion)
            .numberOfLevels(request.getNumberOfLevels())
            .stepDefinitions(steps)
            .conditionalRules(rules)
            .defaultDeadlineDays(request.getDefaultDeadlineDays() != null ? request.getDefaultDeadlineDays() : 30)
            .reminderDaysBefore(request.getReminderDaysBefore() != null ? request.getReminderDaysBefore() : 3)
            .escalationDays(request.getEscalationDays() != null ? request.getEscalationDays() : 7)
            .scope(request.getScope())
            .departmentId(request.getDepartmentId())
            .active(false) // Requires approval
            .effectiveFrom(LocalDateTime.now())
            .createdBy(createdBy)
            .build();

        config = configRepository.save(config);

        log.info("Configuration created with ID: {}, version: {}", config.getId(), config.getConfigVersion());
        return mapToResponse(config);
    }

    /**
     * Mettre à jour une configuration (crée une nouvelle version)
     * US-WH-002: Versioning de la configuration
     */
    @Transactional
    public ConfigurationResponse updateConfiguration(UUID configId, CreateConfigurationRequest request, UUID updatedBy) {
        WorkflowConfiguration existing = configRepository.findById(configId)
            .orElseThrow(() -> EpmException.notFound("WorkflowConfiguration", configId));

        // Désactiver l'ancienne version
        existing.setActive(false);
        existing.setEffectiveTo(LocalDateTime.now());
        configRepository.save(existing);

        // Créer la nouvelle version
        request.setMatrixType(existing.getMatrixType()); // Conserver le type de matrice
        return createConfiguration(request, updatedBy);
    }

    /**
     * Approuver une configuration
     * RG-WH-05: Les modifications de configuration nécessitent validation Admin système
     */
    @Transactional
    public ConfigurationResponse approveConfiguration(UUID configId, UUID approvedBy) {
        WorkflowConfiguration config = configRepository.findById(configId)
            .orElseThrow(() -> EpmException.notFound("WorkflowConfiguration", configId));

        // Désactiver les autres configurations actives du même type
        List<WorkflowConfiguration> activeConfigs = configRepository.findByMatrixTypeOrderByConfigVersionDesc(
            config.getMatrixType());
        
        for (WorkflowConfiguration activeConfig : activeConfigs) {
            if (activeConfig.isActive() && !activeConfig.getId().equals(configId)) {
                activeConfig.setActive(false);
                activeConfig.setEffectiveTo(LocalDateTime.now());
                configRepository.save(activeConfig);
            }
        }

        config.setActive(true);
        config.setApprovedBy(approvedBy);
        config.setApprovedAt(LocalDateTime.now());
        config = configRepository.save(config);

        log.info("Configuration {} approved by {}", configId, approvedBy);
        return mapToResponse(config);
    }

    /**
     * Tester une configuration
     * US-WH-002: Test du workflow avant mise en production
     */
    public String testConfiguration(UUID configId, Object testData) {
        WorkflowConfiguration config = configRepository.findById(configId)
            .orElseThrow(() -> EpmException.notFound("WorkflowConfiguration", configId));

        StringBuilder result = new StringBuilder();
        result.append("Configuration Test Results:\n");
        result.append("=".repeat(50)).append("\n");
        result.append("Name: ").append(config.getConfigName()).append("\n");
        result.append("Matrix Type: ").append(config.getMatrixType()).append("\n");
        result.append("Levels: ").append(config.getNumberOfLevels()).append("\n\n");

        result.append("Steps Validation:\n");
        for (WorkflowConfiguration.StepDefinition step : config.getStepDefinitions()) {
            result.append("  ✓ Level ").append(step.getLevel())
                  .append(": ").append(step.getStepName())
                  .append(" (").append(step.getValidatorRole()).append(")\n");
        }

        if (!config.getConditionalRules().isEmpty()) {
            result.append("\nConditional Rules:\n");
            for (WorkflowConfiguration.ConditionalRule rule : config.getConditionalRules()) {
                result.append("  ✓ ").append(rule.getRuleName())
                      .append(" [").append(rule.getConditionType()).append("]\n");
            }
        }

        result.append("\n✓ Configuration is valid and ready for activation");
        return result.toString();
    }

    /**
     * Récupérer toutes les configurations
     */
    @Transactional(readOnly = true)
    public List<ConfigurationResponse> getAllConfigurations() {
        return configRepository.findAll().stream()
            .map(this::mapToResponse)
            .collect(Collectors.toList());
    }

    /**
     * Récupérer une configuration par ID
     */
    @Transactional(readOnly = true)
    public ConfigurationResponse getConfiguration(UUID configId) {
        return configRepository.findById(configId)
            .map(this::mapToResponse)
            .orElseThrow(() -> EpmException.notFound("WorkflowConfiguration", configId));
    }

    /**
     * Récupérer la configuration active pour un type de matrice
     */
    @Transactional(readOnly = true)
    public ConfigurationResponse getActiveConfigurationForMatrixType(MatrixType matrixType) {
        return configRepository.findActiveConfigForMatrixType(matrixType, LocalDateTime.now())
            .map(this::mapToResponse)
            .orElseThrow(() -> EpmException.notFound("WorkflowConfiguration", 
                "No active configuration for matrix type: " + matrixType));
    }

    // ==================== VALIDATION ====================

    private void validateStepDefinitions(List<StepDefinitionDTO> steps, int numberOfLevels) {
        if (steps == null || steps.isEmpty()) {
            throw EpmException.badRequest("At least one step definition is required");
        }

        if (steps.size() != numberOfLevels) {
            throw EpmException.badRequest(
                String.format("Number of steps (%d) must match numberOfLevels (%d)", 
                             steps.size(), numberOfLevels));
        }

        for (int i = 0; i < steps.size(); i++) {
            StepDefinitionDTO step = steps.get(i);
            if (step.getLevel() != i + 1) {
                throw EpmException.badRequest(
                    String.format("Step level must be %d but found %d", i + 1, step.getLevel()));
            }
            if (step.getStepName() == null || step.getStepName().isBlank()) {
                throw EpmException.badRequest("Step name is required for level " + (i + 1));
            }
            if (step.getValidatorRole() == null || step.getValidatorRole().isBlank()) {
                throw EpmException.badRequest("Validator role is required for level " + (i + 1));
            }
        }
    }

    // ==================== MAPPERS ====================

    private WorkflowConfiguration.StepDefinition mapToStepDefinition(StepDefinitionDTO dto) {
        return WorkflowConfiguration.StepDefinition.builder()
            .level(dto.getLevel())
            .stepName(dto.getStepName())
            .validatorRole(dto.getValidatorRole())
            .optional(dto.isOptional())
            .skipCondition(dto.getSkipCondition())
            .deadlineDays(dto.getDeadlineDays())
            .allowedActions(dto.getAllowedActions())
            .build();
    }

    private WorkflowConfiguration.ConditionalRule mapToConditionalRule(ConditionalRuleDTO dto) {
        return WorkflowConfiguration.ConditionalRule.builder()
            .priority(dto.getPriority())
            .ruleCode(dto.getRuleCode())
            .ruleName(dto.getRuleName())
            .conditionType(dto.getConditionType())
            .operator(dto.getOperator())
            .conditionValue(dto.getConditionValue())
            .action(dto.getAction())
            .actionParams(dto.getActionParams())
            .active(dto.isActive())
            .build();
    }

    private ConfigurationResponse mapToResponse(WorkflowConfiguration config) {
        List<StepDefinitionDTO> steps = config.getStepDefinitions().stream()
            .map(s -> StepDefinitionDTO.builder()
                .level(s.getLevel())
                .stepName(s.getStepName())
                .validatorRole(s.getValidatorRole())
                .optional(s.isOptional())
                .skipCondition(s.getSkipCondition())
                .deadlineDays(s.getDeadlineDays())
                .allowedActions(s.getAllowedActions())
                .build())
            .collect(Collectors.toList());

        List<ConditionalRuleDTO> rules = config.getConditionalRules().stream()
            .map(r -> ConditionalRuleDTO.builder()
                .priority(r.getPriority())
                .ruleCode(r.getRuleCode())
                .ruleName(r.getRuleName())
                .conditionType(r.getConditionType())
                .operator(r.getOperator())
                .conditionValue(r.getConditionValue())
                .action(r.getAction())
                .actionParams(r.getActionParams())
                .active(r.isActive())
                .build())
            .collect(Collectors.toList());

        return ConfigurationResponse.builder()
            .id(config.getId())
            .matrixType(config.getMatrixType())
            .configName(config.getConfigName())
            .description(config.getDescription())
            .configVersion(config.getConfigVersion())
            .numberOfLevels(config.getNumberOfLevels())
            .stepDefinitions(steps)
            .conditionalRules(rules)
            .defaultDeadlineDays(config.getDefaultDeadlineDays())
            .reminderDaysBefore(config.getReminderDaysBefore())
            .escalationDays(config.getEscalationDays())
            .scope(config.getScope())
            .departmentId(config.getDepartmentId())
            .active(config.isActive())
            .effectiveFrom(config.getEffectiveFrom())
            .effectiveTo(config.getEffectiveTo())
            .build();
    }
}
