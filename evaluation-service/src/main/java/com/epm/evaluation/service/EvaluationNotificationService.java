package com.epm.evaluation.service;

import com.epm.evaluation.entity.EvaluationAlert;
import com.epm.evaluation.entity.IndividualEvaluation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

/**
 * Service de notification pour les évaluations individuelles
 * Epic 16 - Notifications et alertes
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class EvaluationNotificationService {

    // TODO: Inject NotificationClient

    @Async
    public void notifyEmployeeEvaluationStarted(IndividualEvaluation evaluation) {
        log.info("Notifying employee {} about evaluation start: {}", 
                evaluation.getEmployeeId(), evaluation.getEvaluationCode());
        
        String subject = "[Action requise] Auto-évaluation à compléter - " + evaluation.getEvaluationCode();
        String message = String.format(
            "Votre manager %s a initié une évaluation de vos compétences.\n\n" +
            "Date limite pour l'auto-évaluation: %s\n\n" +
            "Veuillez vous connecter pour compléter votre auto-évaluation.",
            evaluation.getManagerName(),
            evaluation.getSelfEvalDeadline()
        );
        
        // TODO: Send email and in-app notification
        log.debug("Notification sent to employee: {}", evaluation.getEmployeeId());
    }

    @Async
    public void notifyManagerSelfEvalCompleted(IndividualEvaluation evaluation) {
        log.info("Notifying manager {} about self-evaluation completion: {}", 
                evaluation.getManagerId(), evaluation.getEvaluationCode());
        
        String subject = "[Action requise] Évaluation manager à compléter - " + evaluation.getEvaluationCode();
        String message = String.format(
            "%s a complété son auto-évaluation.\n\n" +
            "Date limite pour votre évaluation: %s\n\n" +
            "Veuillez vous connecter pour compléter votre évaluation.",
            evaluation.getEmployeeName(),
            evaluation.getMgrEvalDeadline()
        );
        
        // TODO: Send email and in-app notification
        log.debug("Notification sent to manager: {}", evaluation.getManagerId());
    }

    @Async
    public void notifyHRBPSignificantGap(IndividualEvaluation evaluation, EvaluationAlert alert) {
        log.info("Sending HRBP alert for significant gap in evaluation: {}", 
                evaluation.getEvaluationCode());
        
        String subject = "[ALERTE] Écart significatif détecté - " + evaluation.getEvaluationCode();
        String message = String.format(
            "Un écart significatif (> 2 niveaux) a été détecté lors de l'évaluation.\n\n" +
            "Collaborateur: %s\n" +
            "Compétence: %s\n" +
            "Auto-évaluation: %d/5\n" +
            "Évaluation manager: %d/5\n" +
            "Écart: %d niveaux\n\n" +
            "Veuillez examiner cette situation.",
            evaluation.getEmployeeName(),
            alert.getCompetencyName(),
            alert.getSelfLevel(),
            alert.getManagerLevel(),
            alert.getGap()
        );
        
        // TODO: Send to department HRBP
        log.debug("HRBP alert sent for evaluation: {}", evaluation.getEvaluationCode());
    }

    @Async
    public void notifyEmployeeValidation(IndividualEvaluation evaluation) {
        log.info("Notifying employee {} about evaluation validation: {}", 
                evaluation.getEmployeeId(), evaluation.getEvaluationCode());
        
        String subject = "[Validé] Votre évaluation de compétences - " + evaluation.getEvaluationCode();
        String message = String.format(
            "Votre évaluation de compétences a été validée par %s.\n\n" +
            "Vous pouvez consulter les résultats dans votre profil.",
            evaluation.getManagerName()
        );
        
        // TODO: Send email and in-app notification
        log.debug("Validation notification sent to employee: {}", evaluation.getEmployeeId());
    }

    /**
     * RG-EMI-08: Relances automatiques envoyées à J-3 et J-1 avant expiration du délai
     */
    @Async
    public void sendReminder(IndividualEvaluation evaluation, String recipientType, int daysRemaining) {
        log.info("Sending {} reminder for evaluation: {}, {} days remaining", 
                recipientType, evaluation.getEvaluationCode(), daysRemaining);
        
        String subject = String.format("[Rappel J-%d] %s à compléter", 
            daysRemaining, recipientType.equals("employee") ? "Auto-évaluation" : "Évaluation manager");
        
        // TODO: Send reminder
        log.debug("Reminder sent for evaluation: {}", evaluation.getEvaluationCode());
    }
}
