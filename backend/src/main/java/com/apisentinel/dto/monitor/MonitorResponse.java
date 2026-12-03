package com.apisentinel.dto.monitor;

import com.apisentinel.entity.ApiStatus;
import com.apisentinel.entity.AuthType;
import com.apisentinel.entity.HttpMethodType;

import java.time.LocalDateTime;
import java.util.UUID;

public class MonitorResponse {
    private UUID id;
    private String name;
    private String endpointUrl;
    private HttpMethodType httpMethod;
    private Integer expectedStatus;
    private Integer intervalSeconds;
    private Integer timeoutSeconds;
    private Integer latencyThreshold;
    private String expectedKeyword;
    private String headers;
    private String requestBody;
    private AuthType authenticationType;
    private ApiStatus currentStatus;
    private Integer consecutiveFailures;
    private Boolean isActive;
    private Integer lastResponseTimeMs;
    private LocalDateTime lastChecked;
    private LocalDateTime createdAt;

    public MonitorResponse() {}

    public MonitorResponse(UUID id, String name, String endpointUrl, HttpMethodType httpMethod, Integer expectedStatus,
                           Integer intervalSeconds, Integer timeoutSeconds, Integer latencyThreshold, String expectedKeyword,
                           String headers, String requestBody, AuthType authenticationType, ApiStatus currentStatus,
                           Integer consecutiveFailures, Boolean isActive, Integer lastResponseTimeMs, LocalDateTime lastChecked,
                           LocalDateTime createdAt) {
        this.id = id;
        this.name = name;
        this.endpointUrl = endpointUrl;
        this.httpMethod = httpMethod;
        this.expectedStatus = expectedStatus;
        this.intervalSeconds = intervalSeconds;
        this.timeoutSeconds = timeoutSeconds;
        this.latencyThreshold = latencyThreshold;
        this.expectedKeyword = expectedKeyword;
        this.headers = headers;
        this.requestBody = requestBody;
        this.authenticationType = authenticationType;
        this.currentStatus = currentStatus;
        this.consecutiveFailures = consecutiveFailures;
        this.isActive = isActive;
        this.lastResponseTimeMs = lastResponseTimeMs;
        this.lastChecked = lastChecked;
        this.createdAt = createdAt;
    }

    public static MonitorResponseBuilder builder() {
        return new MonitorResponseBuilder();
    }

    public static class MonitorResponseBuilder {
        private UUID id;
        private String name;
        private String endpointUrl;
        private HttpMethodType httpMethod;
        private Integer expectedStatus;
        private Integer intervalSeconds;
        private Integer timeoutSeconds;
        private Integer latencyThreshold;
        private String expectedKeyword;
        private String headers;
        private String requestBody;
        private AuthType authenticationType;
        private ApiStatus currentStatus;
        private Integer consecutiveFailures;
        private Boolean isActive;
        private Integer lastResponseTimeMs;
        private LocalDateTime lastChecked;
        private LocalDateTime createdAt;

        public MonitorResponseBuilder id(UUID id) { this.id = id; return this; }
        public MonitorResponseBuilder name(String name) { this.name = name; return this; }
        public MonitorResponseBuilder endpointUrl(String endpointUrl) { this.endpointUrl = endpointUrl; return this; }
        public MonitorResponseBuilder httpMethod(HttpMethodType httpMethod) { this.httpMethod = httpMethod; return this; }
        public MonitorResponseBuilder expectedStatus(Integer expectedStatus) { this.expectedStatus = expectedStatus; return this; }
        public MonitorResponseBuilder intervalSeconds(Integer intervalSeconds) { this.intervalSeconds = intervalSeconds; return this; }
        public MonitorResponseBuilder timeoutSeconds(Integer timeoutSeconds) { this.timeoutSeconds = timeoutSeconds; return this; }
        public MonitorResponseBuilder latencyThreshold(Integer latencyThreshold) { this.latencyThreshold = latencyThreshold; return this; }
        public MonitorResponseBuilder expectedKeyword(String expectedKeyword) { this.expectedKeyword = expectedKeyword; return this; }
        public MonitorResponseBuilder headers(String headers) { this.headers = headers; return this; }
        public MonitorResponseBuilder requestBody(String requestBody) { this.requestBody = requestBody; return this; }
        public MonitorResponseBuilder authenticationType(AuthType authenticationType) { this.authenticationType = authenticationType; return this; }
        public MonitorResponseBuilder currentStatus(ApiStatus currentStatus) { this.currentStatus = currentStatus; return this; }
        public MonitorResponseBuilder consecutiveFailures(Integer consecutiveFailures) { this.consecutiveFailures = consecutiveFailures; return this; }
        public MonitorResponseBuilder isActive(Boolean isActive) { this.isActive = isActive; return this; }
        public MonitorResponseBuilder lastResponseTimeMs(Integer lastResponseTimeMs) { this.lastResponseTimeMs = lastResponseTimeMs; return this; }
        public MonitorResponseBuilder lastChecked(LocalDateTime lastChecked) { this.lastChecked = lastChecked; return this; }
        public MonitorResponseBuilder createdAt(LocalDateTime createdAt) { this.createdAt = createdAt; return this; }

        public MonitorResponse build() {
            return new MonitorResponse(id, name, endpointUrl, httpMethod, expectedStatus, intervalSeconds, timeoutSeconds,
                    latencyThreshold, expectedKeyword, headers, requestBody, authenticationType, currentStatus, consecutiveFailures,
                    isActive, lastResponseTimeMs, lastChecked, createdAt);
        }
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

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
