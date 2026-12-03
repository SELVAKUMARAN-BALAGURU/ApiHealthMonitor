package com.apisentinel.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "monitored_apis", indexes = {
    @Index(name = "idx_monitored_apis_org", columnList = "organization_id"),
    @Index(name = "idx_monitored_apis_status", columnList = "current_status"),
    @Index(name = "idx_monitored_apis_active", columnList = "is_active")
})
public class MonitoredApi {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, length = 150)
    private String name;

    @Column(nullable = false, length = 1000)
    private String endpointUrl;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private HttpMethodType httpMethod;

    @Column(nullable = false)
    private Integer expectedStatus = 200;

    @Column(nullable = false)
    private Integer intervalSeconds = 60;

    @Column(nullable = false)
    private Integer timeoutSeconds = 5;

    @Column(nullable = false)
    private Integer latencyThreshold = 1000;

    @Column(length = 255)
    private String expectedKeyword;

    @Column(columnDefinition = "TEXT")
    private String headers;

    @Column(columnDefinition = "TEXT")
    private String requestBody;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private AuthType authenticationType = AuthType.NONE;

    @Column(columnDefinition = "TEXT")
    private String encryptedCredentials;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ApiStatus currentStatus = ApiStatus.UP;

    @Column(nullable = false)
    private Integer consecutiveFailures = 0;

    @Column(nullable = false)
    private Boolean isActive = true;

    private Integer lastResponseTimeMs;

    private LocalDateTime lastChecked;

    @com.fasterxml.jackson.annotation.JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "organization_id")
    private Organization organization;

    @com.fasterxml.jackson.annotation.JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by_id")
    private User createdBy;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    public MonitoredApi() {}

    @PrePersist
    protected void onCreate() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
        if (expectedStatus == null) expectedStatus = 200;
        if (intervalSeconds == null) intervalSeconds = 60;
        if (timeoutSeconds == null) timeoutSeconds = 5;
        if (latencyThreshold == null) latencyThreshold = 1000;
        if (authenticationType == null) authenticationType = AuthType.NONE;
        if (currentStatus == null) currentStatus = ApiStatus.UP;
        if (consecutiveFailures == null) consecutiveFailures = 0;
        if (isActive == null) isActive = true;
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEndpointUrl() { return endpointUrl; }
    public void setEndpointUrl(String endpointUrl) { this.endpointUrl = endpointUrl; }

    public HttpMethodType getHttpMethod() { return httpMethod; }
    public void setHttpMethod(HttpMethodType httpMethod) { this.httpMethod = httpMethod; }

    public Integer getExpectedStatus() { return expectedStatus; }
    public void setExpectedStatus(Integer expectedStatus) { this.expectedStatus = expectedStatus; }

    public Integer getIntervalSeconds() { return intervalSeconds; }
    public void setIntervalSeconds(Integer intervalSeconds) { this.intervalSeconds = intervalSeconds; }

    public Integer getTimeoutSeconds() { return timeoutSeconds; }
    public void setTimeoutSeconds(Integer timeoutSeconds) { this.timeoutSeconds = timeoutSeconds; }

    public Integer getLatencyThreshold() { return latencyThreshold; }
    public void setLatencyThreshold(Integer latencyThreshold) { this.latencyThreshold = latencyThreshold; }

    public String getExpectedKeyword() { return expectedKeyword; }
    public void setExpectedKeyword(String expectedKeyword) { this.expectedKeyword = expectedKeyword; }

    public String getHeaders() { return headers; }
    public void setHeaders(String headers) { this.headers = headers; }

    public String getRequestBody() { return requestBody; }
    public void setRequestBody(String requestBody) { this.requestBody = requestBody; }

    public AuthType getAuthenticationType() { return authenticationType; }
    public void setAuthenticationType(AuthType authenticationType) { this.authenticationType = authenticationType; }

    public String getEncryptedCredentials() { return encryptedCredentials; }
    public void setEncryptedCredentials(String encryptedCredentials) { this.encryptedCredentials = encryptedCredentials; }

    public ApiStatus getCurrentStatus() { return currentStatus; }
    public void setCurrentStatus(ApiStatus currentStatus) { this.currentStatus = currentStatus; }

    public Integer getConsecutiveFailures() { return consecutiveFailures; }
    public void setConsecutiveFailures(Integer consecutiveFailures) { this.consecutiveFailures = consecutiveFailures; }

    public Boolean getIsActive() { return isActive; }
    public void setIsActive(Boolean isActive) { this.isActive = isActive; }

    public Integer getLastResponseTimeMs() { return lastResponseTimeMs; }
    public void setLastResponseTimeMs(Integer lastResponseTimeMs) { this.lastResponseTimeMs = lastResponseTimeMs; }

    public LocalDateTime getLastChecked() { return lastChecked; }
    public void setLastChecked(LocalDateTime lastChecked) { this.lastChecked = lastChecked; }

    public Organization getOrganization() { return organization; }
    public void setOrganization(Organization organization) { this.organization = organization; }

    public User getCreatedBy() { return createdBy; }
    public void setCreatedBy(User createdBy) { this.createdBy = createdBy; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
