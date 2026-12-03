package com.apisentinel.entity;

import jakarta.persistence.*;
import java.util.UUID;

@Entity
@Table(name = "user_notification_preferences")
public class UserNotificationPreference {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @Column(nullable = false)
    private Boolean emailEnabled = true;

    @Column(nullable = false)
    private Boolean incidentAlerts = true;

    @Column(nullable = false)
    private Boolean recoveryAlerts = true;

    public UserNotificationPreference() {}

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

    public Boolean getEmailEnabled() { return emailEnabled; }
    public void setEmailEnabled(Boolean emailEnabled) { this.emailEnabled = emailEnabled; }

    public Boolean getIncidentAlerts() { return incidentAlerts; }
    public void setIncidentAlerts(Boolean incidentAlerts) { this.incidentAlerts = incidentAlerts; }

    public Boolean getRecoveryAlerts() { return recoveryAlerts; }
    public void setRecoveryAlerts(Boolean recoveryAlerts) { this.recoveryAlerts = recoveryAlerts; }
}
