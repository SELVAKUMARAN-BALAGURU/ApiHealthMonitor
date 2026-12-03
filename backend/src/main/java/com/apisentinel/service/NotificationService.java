package com.apisentinel.service;

import com.apisentinel.dto.notification.NotificationDto;
import com.apisentinel.dto.notification.NotificationPreferenceDto;
import com.apisentinel.entity.Incident;
import com.apisentinel.entity.Notification;
import com.apisentinel.entity.User;
import com.apisentinel.entity.UserNotificationPreference;
import com.apisentinel.repository.NotificationRepository;
import com.apisentinel.repository.UserNotificationPreferenceRepository;
import com.apisentinel.repository.UserRepository;
import com.apisentinel.security.SecurityUtils;
import com.apisentinel.websocket.WebSocketService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class NotificationService {

    private static final Logger log = LoggerFactory.getLogger(NotificationService.class);

    private final NotificationRepository notificationRepository;
    private final UserNotificationPreferenceRepository preferenceRepository;
    private final UserRepository userRepository;
    private final SecurityUtils securityUtils;
    private final WebSocketService webSocketService;
    private final JavaMailSender mailSender;

    public NotificationService(NotificationRepository notificationRepository,
                               UserNotificationPreferenceRepository preferenceRepository,
                               UserRepository userRepository,
                               SecurityUtils securityUtils,
                               WebSocketService webSocketService,
                               JavaMailSender mailSender) {
        this.notificationRepository = notificationRepository;
        this.preferenceRepository = preferenceRepository;
        this.userRepository = userRepository;
        this.securityUtils = securityUtils;
        this.webSocketService = webSocketService;
        this.mailSender = mailSender;
    }

    @Async("taskExecutor")
    public void notifyIncidentCreated(Incident incident) {
        if (incident.getApi() == null || incident.getApi().getOrganization() == null) {
            return;
        }

        UUID orgId = incident.getApi().getOrganization().getId();
        List<User> members = userRepository.findByOrganizationId(orgId);

        for (User user : members) {
            UserNotificationPreference prefs = preferenceRepository.findByUserId(user.getId())
                    .orElseGet(() -> {
                        UserNotificationPreference p = new UserNotificationPreference();
                        p.setUser(user);
                        return p;
                    });

            if (Boolean.TRUE.equals(prefs.getIncidentAlerts())) {
                String title = "Incident Triggered: " + incident.getTitle();
                String message = String.format("API '%s' failed health checks. Severity: %s. Code: %s",
                        incident.getApi().getName(), incident.getSeverity(), incident.getIncidentCode());

                createInAppNotification(user, title, message, "INCIDENT");

                if (Boolean.TRUE.equals(prefs.getEmailEnabled())) {
                    sendIncidentEmail(user.getEmail(), incident);
                }
            }
        }
    }

    @Async("taskExecutor")
    public void notifyIncidentResolved(Incident incident) {
        if (incident.getApi() == null || incident.getApi().getOrganization() == null) {
            return;
        }

        UUID orgId = incident.getApi().getOrganization().getId();
        List<User> members = userRepository.findByOrganizationId(orgId);

        for (User user : members) {
            UserNotificationPreference prefs = preferenceRepository.findByUserId(user.getId())
                    .orElseGet(() -> {
                        UserNotificationPreference p = new UserNotificationPreference();
                        p.setUser(user);
                        return p;
                    });

            if (Boolean.TRUE.equals(prefs.getRecoveryAlerts())) {
                String title = "Incident Resolved: " + incident.getTitle();
                String message = String.format("API '%s' has recovered and incident %s is resolved.",
                        incident.getApi().getName(), incident.getIncidentCode());

                createInAppNotification(user, title, message, "RECOVERY");

                if (Boolean.TRUE.equals(prefs.getEmailEnabled())) {
                    sendRecoveryEmail(user.getEmail(), incident);
                }
            }
        }
    }

    private void createInAppNotification(User user, String title, String message, String type) {
        Notification notification = new Notification();
        notification.setUser(user);
        notification.setTitle(title);
        notification.setMessage(message);
        notification.setNotificationType(type);
        notification.setIsRead(false);
        notification.setCreatedAt(LocalDateTime.now());
        Notification saved = notificationRepository.save(notification);

        NotificationDto dto = NotificationDto.builder()
                .id(saved.getId())
                .title(saved.getTitle())
                .message(saved.getMessage())
                .notificationType(saved.getNotificationType())
                .isRead(saved.getIsRead())
                .createdAt(saved.getCreatedAt())
                .build();

        webSocketService.broadcastNotification(dto);
    }

    private void sendIncidentEmail(String toEmail, Incident incident) {
        try {
            SimpleMailMessage mailMessage = new SimpleMailMessage();
            mailMessage.setTo(toEmail);
            mailMessage.setSubject("[CRITICAL ALERT] API Sentinel Incident: " + incident.getTitle());
            mailMessage.setText(String.format(
                    "API Sentinel Alert\n\n" +
                    "Incident Code: %s\n" +
                    "Affected API: %s\n" +
                    "Endpoint: %s\n" +
                    "Severity: %s\n" +
                    "Status: %s\n" +
                    "Detected At: %s\n\n" +
                    "Description:\n%s\n\n" +
                    "Please log into API Sentinel to investigate and resolve this incident.",
                    incident.getIncidentCode(),
                    incident.getApi().getName(),
                    incident.getApi().getEndpointUrl(),
                    incident.getSeverity(),
                    incident.getStatus(),
                    incident.getCreatedAt(),
                    incident.getDescription()
            ));
            mailSender.send(mailMessage);
            log.info("Dispatched incident alert email to {}", toEmail);
        } catch (Exception e) {
            log.warn("Could not dispatch incident alert email to {}: {}", toEmail, e.getMessage());
        }
    }

    private void sendRecoveryEmail(String toEmail, Incident incident) {
        try {
            SimpleMailMessage mailMessage = new SimpleMailMessage();
            mailMessage.setTo(toEmail);
            mailMessage.setSubject("[RECOVERED] API Sentinel: " + incident.getApi().getName());
            mailMessage.setText(String.format(
                    "API Sentinel Recovery Notice\n\n" +
                    "The API '%s' has passed health checks and the incident %s has been resolved.\n" +
                    "Resolved At: %s\n" +
                    "Resolution Note: %s\n",
                    incident.getApi().getName(),
                    incident.getIncidentCode(),
                    incident.getResolvedAt(),
                    incident.getResolutionNote() != null ? incident.getResolutionNote() : "Automated recovery"
            ));
            mailSender.send(mailMessage);
            log.info("Dispatched recovery notice email to {}", toEmail);
        } catch (Exception e) {
            log.warn("Could not dispatch recovery email to {}: {}", toEmail, e.getMessage());
        }
    }

    @Transactional(readOnly = true)
    public List<NotificationDto> getCurrentUserNotifications() {
        User user = securityUtils.getCurrentUser();
        return notificationRepository.findByUserIdOrderByCreatedAtDesc(user.getId())
                .stream()
                .map(n -> NotificationDto.builder()
                        .id(n.getId())
                        .title(n.getTitle())
                        .message(n.getMessage())
                        .notificationType(n.getNotificationType())
                        .isRead(n.getIsRead())
                        .createdAt(n.getCreatedAt())
                        .build())
                .collect(Collectors.toList());
    }

    @Transactional
    public void markAsRead(UUID notificationId) {
        User user = securityUtils.getCurrentUser();
        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new RuntimeException("Notification not found"));
        if (notification.getUser().getId().equals(user.getId())) {
            notification.setIsRead(true);
            notificationRepository.save(notification);
        }
    }

    @Transactional(readOnly = true)
    public NotificationPreferenceDto getPreferences() {
        User user = securityUtils.getCurrentUser();
        UserNotificationPreference pref = preferenceRepository.findByUserId(user.getId())
                .orElseGet(() -> {
                    UserNotificationPreference p = new UserNotificationPreference();
                    p.setUser(user);
                    p.setEmailEnabled(true);
                    p.setIncidentAlerts(true);
                    p.setRecoveryAlerts(true);
                    return p;
                });

        return NotificationPreferenceDto.builder()
                .emailEnabled(pref.getEmailEnabled())
                .incidentAlerts(pref.getIncidentAlerts())
                .recoveryAlerts(pref.getRecoveryAlerts())
                .build();
    }

    @Transactional
    public NotificationPreferenceDto updatePreferences(NotificationPreferenceDto dto) {
        User user = securityUtils.getCurrentUser();
        UserNotificationPreference pref = preferenceRepository.findByUserId(user.getId())
                .orElseGet(() -> {
                    UserNotificationPreference p = new UserNotificationPreference();
                    p.setUser(user);
                    return p;
                });

        if (dto.getEmailEnabled() != null) pref.setEmailEnabled(dto.getEmailEnabled());
        if (dto.getIncidentAlerts() != null) pref.setIncidentAlerts(dto.getIncidentAlerts());
        if (dto.getRecoveryAlerts() != null) pref.setRecoveryAlerts(dto.getRecoveryAlerts());

        preferenceRepository.save(pref);

        return NotificationPreferenceDto.builder()
                .emailEnabled(pref.getEmailEnabled())
                .incidentAlerts(pref.getIncidentAlerts())
                .recoveryAlerts(pref.getRecoveryAlerts())
                .build();
    }
}
