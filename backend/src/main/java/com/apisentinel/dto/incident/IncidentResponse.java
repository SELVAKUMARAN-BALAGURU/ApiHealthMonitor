package com.apisentinel.dto.incident;

import com.apisentinel.entity.IncidentSeverity;
import com.apisentinel.entity.IncidentStatus;

import java.time.LocalDateTime;
import java.util.UUID;

public class IncidentResponse {
    private UUID id;
    private String incidentCode;
    private UUID apiId;
    private String apiName;
    private String apiEndpoint;
    private String title;
    private String description;
    private IncidentSeverity severity;
    private IncidentStatus status;
    private UUID assignedUserId;
    private String assignedUserName;
    private LocalDateTime createdAt;
    private LocalDateTime acknowledgedAt;
    private LocalDateTime investigatingAt;
    private LocalDateTime resolvedAt;
    private String resolutionNote;

    public IncidentResponse() {}

    public IncidentResponse(UUID id, String incidentCode, UUID apiId, String apiName, String apiEndpoint, String title,
                            String description, IncidentSeverity severity, IncidentStatus status, UUID assignedUserId,
                            String assignedUserName, LocalDateTime createdAt, LocalDateTime acknowledgedAt,
                            LocalDateTime investigatingAt, LocalDateTime resolvedAt, String resolutionNote) {
        this.id = id;
        this.incidentCode = incidentCode;
        this.apiId = apiId;
        this.apiName = apiName;
        this.apiEndpoint = apiEndpoint;
        this.title = title;
        this.description = description;
        this.severity = severity;
        this.status = status;
        this.assignedUserId = assignedUserId;
        this.assignedUserName = assignedUserName;
        this.createdAt = createdAt;
        this.acknowledgedAt = acknowledgedAt;
        this.investigatingAt = investigatingAt;
        this.resolvedAt = resolvedAt;
        this.resolutionNote = resolutionNote;
    }

    public static IncidentResponseBuilder builder() {
        return new IncidentResponseBuilder();
    }

    public static class IncidentResponseBuilder {
        private UUID id;
        private String incidentCode;
        private UUID apiId;
        private String apiName;
        private String apiEndpoint;
        private String title;
        private String description;
        private IncidentSeverity severity;
        private IncidentStatus status;
        private UUID assignedUserId;
        private String assignedUserName;
        private LocalDateTime createdAt;
        private LocalDateTime acknowledgedAt;
        private LocalDateTime investigatingAt;
        private LocalDateTime resolvedAt;
        private String resolutionNote;

        public IncidentResponseBuilder id(UUID id) { this.id = id; return this; }
        public IncidentResponseBuilder incidentCode(String incidentCode) { this.incidentCode = incidentCode; return this; }
        public IncidentResponseBuilder apiId(UUID apiId) { this.apiId = apiId; return this; }
        public IncidentResponseBuilder apiName(String apiName) { this.apiName = apiName; return this; }
        public IncidentResponseBuilder apiEndpoint(String apiEndpoint) { this.apiEndpoint = apiEndpoint; return this; }
        public IncidentResponseBuilder title(String title) { this.title = title; return this; }
        public IncidentResponseBuilder description(String description) { this.description = description; return this; }
        public IncidentResponseBuilder severity(IncidentSeverity severity) { this.severity = severity; return this; }
        public IncidentResponseBuilder status(IncidentStatus status) { this.status = status; return this; }
        public IncidentResponseBuilder assignedUserId(UUID assignedUserId) { this.assignedUserId = assignedUserId; return this; }
        public IncidentResponseBuilder assignedUserName(String assignedUserName) { this.assignedUserName = assignedUserName; return this; }
        public IncidentResponseBuilder createdAt(LocalDateTime createdAt) { this.createdAt = createdAt; return this; }
        public IncidentResponseBuilder acknowledgedAt(LocalDateTime acknowledgedAt) { this.acknowledgedAt = acknowledgedAt; return this; }
        public IncidentResponseBuilder investigatingAt(LocalDateTime investigatingAt) { this.investigatingAt = investigatingAt; return this; }
        public IncidentResponseBuilder resolvedAt(LocalDateTime resolvedAt) { this.resolvedAt = resolvedAt; return this; }
        public IncidentResponseBuilder resolutionNote(String resolutionNote) { this.resolutionNote = resolutionNote; return this; }

        public IncidentResponse build() {
            return new IncidentResponse(id, incidentCode, apiId, apiName, apiEndpoint, title, description, severity,
                    status, assignedUserId, assignedUserName, createdAt, acknowledgedAt, investigatingAt, resolvedAt, resolutionNote);
        }
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public String getIncidentCode() { return incidentCode; }
    public void setIncidentCode(String incidentCode) { this.incidentCode = incidentCode; }

    public UUID getApiId() { return apiId; }
    public void setApiId(UUID apiId) { this.apiId = apiId; }

    public String getApiName() { return apiName; }
    public void setApiName(String apiName) { this.apiName = apiName; }

    public String getApiEndpoint() { return apiEndpoint; }
    public void setApiEndpoint(String apiEndpoint) { this.apiEndpoint = apiEndpoint; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public IncidentSeverity getSeverity() { return severity; }
    public void setSeverity(IncidentSeverity severity) { this.severity = severity; }

    public IncidentStatus getStatus() { return status; }
    public void setStatus(IncidentStatus status) { this.status = status; }

    public UUID getAssignedUserId() { return assignedUserId; }
    public void setAssignedUserId(UUID assignedUserId) { this.assignedUserId = assignedUserId; }

    public String getAssignedUserName() { return assignedUserName; }
    public void setAssignedUserName(String assignedUserName) { this.assignedUserName = assignedUserName; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getAcknowledgedAt() { return acknowledgedAt; }
    public void setAcknowledgedAt(LocalDateTime acknowledgedAt) { this.acknowledgedAt = acknowledgedAt; }

    public LocalDateTime getInvestigatingAt() { return investigatingAt; }
    public void setInvestigatingAt(LocalDateTime investigatingAt) { this.investigatingAt = investigatingAt; }

    public LocalDateTime getResolvedAt() { return resolvedAt; }
    public void setResolvedAt(LocalDateTime resolvedAt) { this.resolvedAt = resolvedAt; }

    public String getResolutionNote() { return resolutionNote; }
    public void setResolutionNote(String resolutionNote) { this.resolutionNote = resolutionNote; }
}
