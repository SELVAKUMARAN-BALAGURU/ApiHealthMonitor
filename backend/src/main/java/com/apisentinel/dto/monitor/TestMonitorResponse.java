package com.apisentinel.dto.monitor;

import com.apisentinel.entity.ApiStatus;

public class TestMonitorResponse {
    private ApiStatus status;
    private Integer httpStatusCode;
    private Integer responseTimeMs;
    private Boolean validationPassed;
    private String message;

    public TestMonitorResponse() {}

    public TestMonitorResponse(ApiStatus status, Integer httpStatusCode, Integer responseTimeMs, Boolean validationPassed, String message) {
        this.status = status;
        this.httpStatusCode = httpStatusCode;
        this.responseTimeMs = responseTimeMs;
        this.validationPassed = validationPassed;
        this.message = message;
    }

    public static TestMonitorResponseBuilder builder() {
        return new TestMonitorResponseBuilder();
    }

    public static class TestMonitorResponseBuilder {
        private ApiStatus status;
        private Integer httpStatusCode;
        private Integer responseTimeMs;
        private Boolean validationPassed;
        private String message;

        public TestMonitorResponseBuilder status(ApiStatus status) { this.status = status; return this; }
        public TestMonitorResponseBuilder httpStatusCode(Integer httpStatusCode) { this.httpStatusCode = httpStatusCode; return this; }
        public TestMonitorResponseBuilder responseTimeMs(Integer responseTimeMs) { this.responseTimeMs = responseTimeMs; return this; }
        public TestMonitorResponseBuilder validationPassed(Boolean validationPassed) { this.validationPassed = validationPassed; return this; }
        public TestMonitorResponseBuilder message(String message) { this.message = message; return this; }
        public TestMonitorResponse build() {
            return new TestMonitorResponse(status, httpStatusCode, responseTimeMs, validationPassed, message);
        }
    }

    public ApiStatus getStatus() { return status; }
    public void setStatus(ApiStatus status) { this.status = status; }

    public Integer getHttpStatusCode() { return httpStatusCode; }
    public void setHttpStatusCode(Integer httpStatusCode) { this.httpStatusCode = httpStatusCode; }

    public Integer getResponseTimeMs() { return responseTimeMs; }
    public void setResponseTimeMs(Integer responseTimeMs) { this.responseTimeMs = responseTimeMs; }

    public Boolean getValidationPassed() { return validationPassed; }
    public void setValidationPassed(Boolean validationPassed) { this.validationPassed = validationPassed; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
}
