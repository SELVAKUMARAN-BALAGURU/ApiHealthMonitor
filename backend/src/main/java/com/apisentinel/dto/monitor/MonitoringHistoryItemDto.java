package com.apisentinel.dto.monitor;

import com.apisentinel.entity.ApiStatus;
import java.time.LocalDateTime;

public class MonitoringHistoryItemDto {
    private Long id;
    private LocalDateTime checkedAt;
    private Integer httpStatusCode;
    private ApiStatus status;
    private Integer responseTimeMs;
    private String errorMessage;
    private Boolean validationPassed;

    public MonitoringHistoryItemDto() {}

    public MonitoringHistoryItemDto(Long id, LocalDateTime checkedAt, Integer httpStatusCode, ApiStatus status,
                                  Integer responseTimeMs, String errorMessage, Boolean validationPassed) {
        this.id = id;
        this.checkedAt = checkedAt;
        this.httpStatusCode = httpStatusCode;
        this.status = status;
        this.responseTimeMs = responseTimeMs;
        this.errorMessage = errorMessage;
        this.validationPassed = validationPassed;
    }

    public static MonitoringHistoryItemDtoBuilder builder() {
        return new MonitoringHistoryItemDtoBuilder();
    }

    public static class MonitoringHistoryItemDtoBuilder {
        private Long id;
        private LocalDateTime checkedAt;
        private Integer httpStatusCode;
        private ApiStatus status;
        private Integer responseTimeMs;
        private String errorMessage;
        private Boolean validationPassed;

        public MonitoringHistoryItemDtoBuilder id(Long id) { this.id = id; return this; }
        public MonitoringHistoryItemDtoBuilder checkedAt(LocalDateTime checkedAt) { this.checkedAt = checkedAt; return this; }
        public MonitoringHistoryItemDtoBuilder httpStatusCode(Integer httpStatusCode) { this.httpStatusCode = httpStatusCode; return this; }
        public MonitoringHistoryItemDtoBuilder status(ApiStatus status) { this.status = status; return this; }
        public MonitoringHistoryItemDtoBuilder responseTimeMs(Integer responseTimeMs) { this.responseTimeMs = responseTimeMs; return this; }
        public MonitoringHistoryItemDtoBuilder errorMessage(String errorMessage) { this.errorMessage = errorMessage; return this; }
        public MonitoringHistoryItemDtoBuilder validationPassed(Boolean validationPassed) { this.validationPassed = validationPassed; return this; }

        public MonitoringHistoryItemDto build() {
            return new MonitoringHistoryItemDto(id, checkedAt, httpStatusCode, status, responseTimeMs, errorMessage, validationPassed);
        }
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public LocalDateTime getCheckedAt() { return checkedAt; }
    public void setCheckedAt(LocalDateTime checkedAt) { this.checkedAt = checkedAt; }

    public Integer getHttpStatusCode() { return httpStatusCode; }
    public void setHttpStatusCode(Integer httpStatusCode) { this.httpStatusCode = httpStatusCode; }

    public ApiStatus getStatus() { return status; }
    public void setStatus(ApiStatus status) { this.status = status; }

    public Integer getResponseTimeMs() { return responseTimeMs; }
    public void setResponseTimeMs(Integer responseTimeMs) { this.responseTimeMs = responseTimeMs; }

    public String getErrorMessage() { return errorMessage; }
    public void setErrorMessage(String errorMessage) { this.errorMessage = errorMessage; }

    public Boolean getValidationPassed() { return validationPassed; }
    public void setValidationPassed(Boolean validationPassed) { this.validationPassed = validationPassed; }
}
