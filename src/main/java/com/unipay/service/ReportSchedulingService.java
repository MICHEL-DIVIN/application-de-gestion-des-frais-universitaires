package com.unipay.service;

import com.unipay.model.ReportData;
import java.time.*;
import java.util.*;

/**
 * Service de planification automatique des rapports
 */
public class ReportSchedulingService {
    private final ReportService reportService;
    private final Map<String, ScheduledTask> scheduledTasks = new HashMap<>();
    private Timer timer;

    public ReportSchedulingService() {
        this.reportService = new ReportService();
        this.timer = new Timer("ReportScheduler", true);
    }

    /**
     * Planifie un rapport à une fréquence donnée
     */
    public void scheduleReport(String reportId, String frequency, String time, String recipients) {
        ScheduledTask task = new ScheduledTask(reportId, frequency, time, recipients);
        scheduledTasks.put(reportId, task);
        
        // Calculer le délai avant la première exécution
        long delay = calculateDelay(frequency, time);
        
        // Calculer la période de répétition
        long period = calculatePeriod(frequency);
        
        // Planifier la tâche
        timer.scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                executeScheduledReport(task);
            }
        }, delay, period);
    }

    /**
     * Annule la planification d'un rapport
     */
    public void cancelScheduledReport(String reportId) {
        ScheduledTask task = scheduledTasks.remove(reportId);
        if (task != null) {
            task.cancel();
        }
    }

    /**
     * Exécute un rapport planifié
     */
    private void executeScheduledReport(ScheduledTask task) {
        try {
            ReportData report = null;
            
            // Sélectionner le type de rapport
            switch(task.getReportId()) {
                case "PAYMENT_BY_DATE" -> {
                    LocalDate today = LocalDate.now();
                    report = reportService.generatePaymentReportByDate(
                        today.minusMonths(1), today
                    );
                }
                case "OVERDUE_STUDENTS" -> {
                    report = reportService.generateOverdueStudentReport();
                }
                case "PAYMENT_RATE" -> {
                    report = reportService.generatePaymentRateReport();
                }
                case "UNPAID" -> {
                    report = reportService.generateUnpaidReport();
                }
                default -> System.out.println("Type de rapport inconnu: " + task.getReportId());
            }

            if (report != null) {
                // Envoyer le rapport par email
                sendReportEmail(report, task.getRecipients());
                
                // Sauvegarder le rapport
                saveReport(report);
                
                System.out.println("Rapport " + task.getReportId() + " généré et envoyé avec succès");
            }
        } catch (Exception e) {
            System.err.println("Erreur lors de l'exécution du rapport " + task.getReportId() + ": " + e.getMessage());
        }
    }

    /**
     * Envoie un rapport par email (stub - à implémenter)
     */
    private void sendReportEmail(ReportData report, String recipients) {
        System.out.println("Envoi du rapport '" + report.getTitle() + "' à: " + recipients);
        // TODO: Implémenter l'envoi d'email avec JavaMail
    }

    /**
     * Sauvegarde un rapport généré (stub - à implémenter)
     */
    private void saveReport(ReportData report) {
        System.out.println("Sauvegarde du rapport: " + report.getTitle());
        // TODO: Implémenter la sauvegarde en PDF/Excel dans un répertoire
    }

    /**
     * Calcule le délai avant la première exécution
     */
    private long calculateDelay(String frequency, String time) {
        String[] timeParts = time.split(":");
        int hours = Integer.parseInt(timeParts[0]);
        int minutes = Integer.parseInt(timeParts[1]);

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime target = now.withHour(hours).withMinute(minutes).withSecond(0);

        if (target.isBefore(now)) {
            if ("DAILY".equals(frequency)) {
                target = target.plusDays(1);
            } else if ("WEEKLY".equals(frequency)) {
                target = target.plusWeeks(1);
            } else if ("MONTHLY".equals(frequency)) {
                target = target.plusMonths(1);
            }
        }

        Duration duration = Duration.between(now, target);
        return duration.toMillis();
    }

    /**
     * Calcule la période de répétition
     */
    private long calculatePeriod(String frequency) {
        return switch(frequency) {
            case "DAILY" -> 24 * 60 * 60 * 1000;
            case "WEEKLY" -> 7 * 24 * 60 * 60 * 1000;
            case "MONTHLY" -> 30 * 24 * 60 * 60 * 1000;
            default -> 24 * 60 * 60 * 1000;
        };
    }

    /**
     * Obtient la liste des tâches planifiées
     */
    public List<Map<String, String>> getScheduledTasks() {
        List<Map<String, String>> tasks = new ArrayList<>();
        for (ScheduledTask task : scheduledTasks.values()) {
            Map<String, String> taskInfo = new HashMap<>();
            taskInfo.put("reportId", task.getReportId());
            taskInfo.put("frequency", task.getFrequency());
            taskInfo.put("time", task.getTime());
            taskInfo.put("recipients", task.getRecipients());
            taskInfo.put("status", "Active");
            tasks.add(taskInfo);
        }
        return tasks;
    }

    /**
     * Arrête le service de planification
     */
    public void shutdown() {
        if (timer != null) {
            timer.cancel();
        }
    }

    /**
     * Classe interne pour représenter une tâche planifiée
     */
    private static class ScheduledTask {
        private final String reportId;
        private final String frequency;
        private final String time;
        private final String recipients;
        private TimerTask timerTask;

        public ScheduledTask(String reportId, String frequency, String time, String recipients) {
            this.reportId = reportId;
            this.frequency = frequency;
            this.time = time;
            this.recipients = recipients;
        }

        public String getReportId() {
            return reportId;
        }

        public String getFrequency() {
            return frequency;
        }

        public String getTime() {
            return time;
        }

        public String getRecipients() {
            return recipients;
        }

        public void setTimerTask(TimerTask task) {
            this.timerTask = task;
        }

        public void cancel() {
            if (timerTask != null) {
                timerTask.cancel();
            }
        }
    }
}
