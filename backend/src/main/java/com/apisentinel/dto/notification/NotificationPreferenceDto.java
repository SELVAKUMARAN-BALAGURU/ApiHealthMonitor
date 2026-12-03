package com.apisentinel.dto.notification;

public class NotificationPreferenceDto {
    private Boolean emailEnabled;
    private Boolean incidentAlerts;
    private Boolean recoveryAlerts;

    public NotificationPreferenceDto() {}

    public NotificationPreferenceDto(Boolean emailEnabled, Boolean incidentAlerts, Boolean recoveryAlerts) {
        this.emailEnabled = emailEnabled;
        this.incidentAlerts = incidentAlerts;
        this.recoveryAlerts = recoveryAlerts;
    }

    public static NotificationPreferenceDtoBuilder builder() {
        return new NotificationPreferenceDtoBuilder();
    }

    public static class NotificationPreferenceDtoBuilder {
        private Boolean emailEnabled;
        private Boolean incidentAlerts;
        private Boolean recoveryAlerts;

        public NotificationPreferenceDtoBuilder emailEnabled(Boolean emailEnabled) { this.emailEnabled = emailEnabled; return this; }
        public NotificationPreferenceDtoBuilder incidentAlerts(Boolean incidentAlerts) { this.incidentAlerts = incidentAlerts; return this; }
        public NotificationPreferenceDtoBuilder recoveryAlerts(Boolean recoveryAlerts) { this.recoveryAlerts = recoveryAlerts; return this; }
        public NotificationPreferenceDto build() {
            return new NotificationPreferenceDto(emailEnabled, incidentAlerts, recoveryAlerts);
        }
    }

    public Boolean getEmailEnabled() { return emailEnabled; }
    public void setEmailEnabled(Boolean emailEnabled) { this.emailEnabled = emailEnabled; }

    public Boolean getIncidentAlerts() { return incidentAlerts; }
    public void setIncidentAlerts(Boolean incidentAlerts) { this.incidentAlerts = incidentAlerts; }

    public Boolean getRecoveryAlerts() { return recoveryAlerts; }
    public void setRecoveryAlerts(Boolean recoveryAlerts) { this.recoveryAlerts = recoveryAlerts; }
}
