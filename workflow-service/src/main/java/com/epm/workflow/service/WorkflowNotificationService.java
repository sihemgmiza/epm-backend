package com.epm.workflow.service;

import com.epm.workflow.entity.WorkflowInstance;
import com.epm.workflow.enums.WorkflowAction;
import com.epm.workflow.enums.WorkflowStatus;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Service de notification pour les workflows
 * Epic 15 - US-WH-003: Notifications à chaque étape
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class WorkflowNotificationService {

    // TODO: Inject NotificationClient for actual notification sending

    /**
     * Envoyer une notification lors d'une transition de workflow
     */
    @Async
    public void sendTransitionNotification(WorkflowInstance workflow, WorkflowAction action, String actorName) {
        log.info("Sending notification for workflow {} - action: {}", workflow.getWorkflowCode(), action);

        switch (action) {
            case VALIDATE -> sendValidationNotification(workflow, actorName);
            case RETURN -> sendReturnNotification(workflow, actorName);
            case REJECT -> sendRejectionNotification(workflow, actorName);
            case SUBMIT -> sendSubmissionNotification(workflow, actorName);
            case ESCALATE -> sendEscalationNotification(workflow, actorName);
            default -> log.debug("No notification required for action: {}", action);
        }
    }

    /**
     * Envoyer un rappel pour les workflows en attente
     * US-WH-003: Rappel automatique configurable (J+3, J+5, J+7)
     */
    @Async
    public void sendReminder(WorkflowInstance workflow, int daysSinceStart) {
        log.info("Sending reminder for workflow {} - {} days since start", 
                workflow.getWorkflowCode(), daysSinceStart);

        String subject = String.format("[Rappel J+%d] Workflow en attente de validation", daysSinceStart);
        String message = buildReminderMessage(workflow, daysSinceStart);

        // TODO: Send via notification service
        // notificationClient.sendEmail(workflow.getCurrentValidatorId(), subject, message);
        // notificationClient.sendInApp(workflow.getCurrentValidatorId(), subject, message);

        log.info("Reminder sent for workflow {}", workflow.getWorkflowCode());
    }

    /**
     * Envoyer une notification d'escalade
     * RG-WH-01: Workflow non terminé après 30 jours est escaladé
     */
    @Async
    public void sendEscalationNotification(WorkflowInstance workflow, String actorName) {
        log.info("Sending escalation notification for workflow {}", workflow.getWorkflowCode());

        String subject = "[ESCALADE] Workflow en retard - " + workflow.getWorkflowCode();
        String message = String.format(
            "Le workflow %s est en retard et a été escaladé.\n" +
            "Type: %s\n" +
            "Date d'échéance: %s\n" +
            "Niveau actuel: N%d\n" +
            "Valideur en attente: %s",
            workflow.getWorkflowCode(),
            workflow.getMatrixType().getLabel(),
            workflow.getDeadline(),
            workflow.getCurrentLevel(),
            workflow.getCurrentValidatorId()
        );

        // TODO: Send to N+1 of current validator
        // notificationClient.sendToManager(workflow.getCurrentValidatorId(), subject, message);
    }

    private void sendValidationNotification(WorkflowInstance workflow, String actorName) {
        if (workflow.getStatus() == WorkflowStatus.VALIDATED) {
            // Workflow terminé - notifier l'initiateur
            String subject = "[Validé] Workflow approuvé - " + workflow.getWorkflowCode();
            String message = String.format(
                "Votre workflow %s a été validé par %s.\n" +
                "Toutes les étapes de validation ont été complétées.",
                workflow.getWorkflowCode(), actorName
            );
            // notificationClient.sendEmail(workflow.getInitiatedBy(), subject, message);
        } else {
            // Passage au niveau suivant - notifier le prochain valideur
            String subject = "[Action requise] Workflow en attente de validation - " + workflow.getWorkflowCode();
            String message = String.format(
                "Le workflow %s requiert votre validation.\n" +
                "Type: %s\n" +
                "Niveau: N%d\n" +
                "Validé par: %s",
                workflow.getWorkflowCode(),
                workflow.getMatrixType().getLabel(),
                workflow.getCurrentLevel(),
                actorName
            );
            // notificationClient.sendEmail(workflow.getCurrentValidatorId(), subject, message);
        }

        // Toujours notifier l'initiateur du changement de statut
        String initiatorMessage = String.format(
            "Votre workflow %s a progressé. Statut actuel: %s",
            workflow.getWorkflowCode(), workflow.getStatus().getLabel()
        );
        // notificationClient.sendInApp(workflow.getInitiatedBy(), "Progression workflow", initiatorMessage);
    }

    private void sendReturnNotification(WorkflowInstance workflow, String actorName) {
        String subject = "[Retourné] Workflow nécessite des modifications - " + workflow.getWorkflowCode();
        String message = String.format(
            "Le workflow %s a été retourné par %s.\n" +
            "Veuillez consulter les commentaires et effectuer les modifications nécessaires.",
            workflow.getWorkflowCode(), actorName
        );
        // notificationClient.sendEmail(workflow.getInitiatedBy(), subject, message);
    }

    private void sendRejectionNotification(WorkflowInstance workflow, String actorName) {
        String subject = "[Rejeté] Workflow refusé - " + workflow.getWorkflowCode();
        String message = String.format(
            "Le workflow %s a été rejeté par %s.\n" +
            "Veuillez consulter les commentaires pour plus de détails.",
            workflow.getWorkflowCode(), actorName
        );
        // notificationClient.sendEmail(workflow.getInitiatedBy(), subject, message);
    }

    private void sendSubmissionNotification(WorkflowInstance workflow, String actorName) {
        String subject = "[Nouveau] Workflow soumis pour validation - " + workflow.getWorkflowCode();
        String message = String.format(
            "Un nouveau workflow %s a été soumis par %s.\n" +
            "Type: %s\n" +
            "Action requise: Validation N1",
            workflow.getWorkflowCode(), actorName, workflow.getMatrixType().getLabel()
        );
        // notificationClient.sendEmail(workflow.getCurrentValidatorId(), subject, message);
    }

    private String buildReminderMessage(WorkflowInstance workflow, int daysSinceStart) {
        return String.format(
            "Le workflow %s est en attente de votre validation depuis %d jours.\n\n" +
            "Type: %s\n" +
            "Initié par: %s\n" +
            "Date d'échéance: %s\n\n" +
            "Veuillez traiter cette demande dans les meilleurs délais.",
            workflow.getWorkflowCode(),
            daysSinceStart,
            workflow.getMatrixType().getLabel(),
            workflow.getInitiatedBy(),
            workflow.getDeadline()
        );
    }

    /**
     * Trouver et envoyer des rappels pour les workflows en retard
     */
    public void processReminders() {
        // This would be called by a scheduled job
        log.info("Processing workflow reminders at {}", LocalDateTime.now());
        // Implementation would query for pending workflows and send appropriate reminders
    }

    /**
     * Traiter les escalades automatiques
     */
    public void processEscalations() {
        // This would be called by a scheduled job
        log.info("Processing workflow escalations at {}", LocalDateTime.now());
        // Implementation would query for overdue workflows and trigger escalations
    }
}
