package com.apisentinel.dto.incident;

import com.apisentinel.entity.IncidentSeverity;
import com.apisentinel.entity.IncidentStatus;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public class IncidentDetailResponse {
    private UUID id;
    private String incidentCode;
    private UUID apiId;
    private String apiName;
    private String apiEndpoint;
    private String httpMethod;
    private Integer expectedStatus;
    private Integer actualStatus;
    private String errorMessage;
    private Integer responseTimeMs;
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
    private List<IncidentTimelineDto> timeline;
    private List<IncidentCommentDto> comments;

    public IncidentDetailResponse() {}

    public IncidentDetailResponse(UUID id, String incidentCode, UUID apiId, String apiName, String apiEndpoint,
                                  String httpMethod, Integer expectedStatus, Integer actualStatus, String errorMessage,
                                  Integer responseTimeMs, String title, String description, IncidentSeverity severity,
                                  IncidentStatus status, UUID assignedUserId, String assignedUserName,
                                  LocalDateTime createdAt, LocalDateTime acknowledgedAt, LocalDateTime investigatingAt,
                                  LocalDateTime resolvedAt, String resolutionNote, List<IncidentTimelineDto> timeline,
                                  List<IncidentCommentDto> comments) {
        this.id = id;
        this.incidentCode = incidentCode;
        this.apiId = apiId;
        this.apiName = apiName;
        this.apiEndpoint = apiEndpoint;
        this.httpMethod = httpMethod;
        this.expectedStatus = expectedStatus;
        this.actualStatus = actualStatus;
        this.errorMessage = errorMessage;
        this.responseTimeMs = responseTimeMs;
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
        this.timeline = timeline;
        this.comments = comments;
    }

    public static IncidentDetailResponseBuilder builder() {
        return new IncidentDetailResponseBuilder();
    }

    public static class IncidentDetailResponseBuilder {
        private UUID id;
        private String incidentCode;
        private UUID apiId;
        private String apiName;
        private String apiEndpoint;
        private String httpMethod;
        private Integer expectedStatus;
        private Integer actualStatus;
        private String errorMessage;
        private Integer responseTimeMs;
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
        private List<IncidentTimelineDto> timeline;
        private List<IncidentCommentDto> comments;

        public IncidentDetailResponseBuilder id(UUID id) { this.id = id; return this; }
        public IncidentDetailResponseBuilder incidentCode(String incidentCode) { this.incidentCode = incidentCode; return this; }
        public IncidentDetailResponseBuilder apiId(UUID apiId) { this.apiId = apiId; return this; }
        public IncidentDetailResponseBuilder apiName(String apiName) { this.apiName = apiName; return this; }
        public IncidentDetailResponseBuilder apiEndpoint(String apiEndpoint) { this.apiEndpoint = apiEndpoint; return this; }
        public IncidentDetailResponseBuilder httpMethod(String httpMethod) { this.httpMethod = httpMethod; return this; }
        public IncidentDetailResponseBuilder expectedStatus(Integer expectedStatus) { this.expectedStatus = expectedStatus; return this; }
        public IncidentDetailResponseBuilder actualStatus(Integer actualStatus) { this.actualStatus = actualStatus; return this; }
        public IncidentDetailResponseBuilder errorMessage(String errorMessage) { this.errorMessage = errorMessage; return this; }
        public IncidentDetailResponseBuilder responseTimeMs(Integer responseTimeMs) { this.responseTimeMs = responseTimeMs; return this; }
        public IncidentDetailResponseBuilder title(String title) { this.title = title; return this; }
        public IncidentDetailResponseBuilder description(String description) { this.description = description; return this; }
        public IncidentDetailResponseBuilder severity(IncidentSeverity severity) { this.severity = severity; return this; }
        public IncidentDetailResponseBuilder status(IncidentStatus status) { this.status = status; return this; }
        public IncidentDetailResponseBuilder assignedUserId(UUID assignedUserId) { this.assignedUserId = assignedUserId; return this; }
        public IncidentDetailResponseBuilder assignedUserName(String assignedUserName) { this.assignedUserName = assignedUserName; return this; }
        public IncidentDetailResponseBuilder createdAt(LocalDateTime createdAt) { this.createdAt = createdAt; return this; }
        public IncidentDetailResponseBuilder acknowledgedAt(LocalDateTime acknowledgedAt) { this.acknowledgedAt = acknowledgedAt; return this; }
        public IncidentDetailResponseBuilder investigatingAt(LocalDateTime investigatingAt) { this.investigatingAt = investigatingAt; return this; }
        public IncidentDetailResponseBuilder resolvedAt(LocalDateTime resolvedAt) { this.resolvedAt = resolvedAt; return this; }
        public IncidentDetailResponseBuilder resolutionNote(String resolutionNote) { this.resolutionNote = resolutionNote; return this; }
        public IncidentDetailResponseBuilder timeline(List<IncidentTimelineDto> timeline) { this.timeline = timeline; return this; }
        public IncidentDetailResponseBuilder comments(List<IncidentCommentDto> comments) { this.comments = comments; return this; }

        public IncidentDetailResponse build() {
            return new IncidentDetailResponse(id, incidentCode, apiId, apiName, apiEndpoint, httpMethod, expectedStatus,
                    actualStatus, errorMessage, responseTimeMs, title, description, severity, status, assignedUserId,
                    assignedUserName, createdAt, acknowledgedAt, investigatingAt, resolvedAt, resolutionNote, timeline, comments);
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

    public String getHttpMethod() { return httpMethod; }
    public void setHttpMethod(String httpMethod) { this.httpMethod = httpMethod; }

    public Integer getExpectedStatus() { return expectedStatus; }
    public void setExpectedStatus(Integer expectedStatus) { this.expectedStatus = expectedStatus; }

    public Integer getActualStatus() { return actualStatus; }
    public void setActualStatus(Integer actualStatus) { this.actualStatus = actualStatus; }

    public String getErrorMessage() { return errorMessage; }
    public void setErrorMessage(String errorMessage) { this.errorMessage = errorMessage; }

    public Integer getResponseTimeMs() { return responseTimeMs; }
    public void setResponseTimeMs(Integer responseTimeMs) { this.responseTimeMs = responseTimeMs; }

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

    public List<IncidentTimelineDto> getTimeline() { return timeline; }
    public void setTimeline(List<IncidentTimelineDto> timeline) { this.timeline = timeline; }

    public List<IncidentCommentDto> getComments() { return comments; }
    public void setComments(List<IncidentCommentDto> comments) { this.comments = comments; }
}
