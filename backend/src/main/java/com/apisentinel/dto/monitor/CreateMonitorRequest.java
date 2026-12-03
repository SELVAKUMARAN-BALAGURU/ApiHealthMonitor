package com.apisentinel.dto.monitor;

import com.apisentinel.entity.AuthType;
import com.apisentinel.entity.HttpMethodType;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class CreateMonitorRequest {
    @NotBlank(message = "API name is required")
    private String name;

    @NotBlank(message = "Endpoint URL is required")
    private String endpointUrl;

    @NotNull(message = "HTTP method is required")
    private HttpMethodType httpMethod;

    @NotNull(message = "Expected HTTP status code is required")
    private Integer expectedStatus = 200;

    @Min(value = 5, message = "Monitoring interval must be at least 5 seconds")
    @Max(value = 86400, message = "Monitoring interval must not exceed 24 hours")
    private Integer intervalSeconds = 60;

    @Min(value = 1, message = "Timeout must be at least 1 second")
    @Max(value = 60, message = "Timeout must not exceed 60 seconds")
    private Integer timeoutSeconds = 5;

    @Min(value = 50, message = "Latency threshold must be at least 50ms")
    private Integer latencyThreshold = 1000;

    private String expectedKeyword;
    private String headers;
    private String requestBody;
    private AuthType authenticationType = AuthType.NONE;
    private String credentials;

    public CreateMonitorRequest() {}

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

    public String getCredentials() { return credentials; }
    public void setCredentials(String credentials) { this.credentials = credentials; }
}
