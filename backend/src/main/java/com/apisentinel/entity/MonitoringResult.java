package com.apisentinel.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "monitoring_results", indexes = {
    @Index(name = "idx_results_api_checked", columnList = "api_id, checked_at DESC"),
    @Index(name = "idx_results_checked_at", columnList = "checked_at")
})
public class MonitoringResult {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "api_id", nullable = false)
    private MonitoredApi api;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ApiStatus status;

    private Integer httpStatusCode;

    @Column(nullable = false)
    private Integer responseTimeMs;

    @Column(columnDefinition = "TEXT")
    private String errorMessage;

    @Column(nullable = false)
    private Boolean validationPassed = true;

    @Column(nullable = false)
    private LocalDateTime checkedAt;

    public MonitoringResult() {}

    @PrePersist
    protected void onCreate() {
        if (checkedAt == null) {
            checkedAt = LocalDateTime.now();
        }
        if (validationPassed == null) {
            validationPassed = true;
        }
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public MonitoredApi getApi() { return api; }
    public void setApi(MonitoredApi api) { this.api = api; }

    public ApiStatus getStatus() { return status; }
    public void setStatus(ApiStatus status) { this.status = status; }

    public Integer getHttpStatusCode() { return httpStatusCode; }
    public void setHttpStatusCode(Integer httpStatusCode) { this.httpStatusCode = httpStatusCode; }

    public Integer getResponseTimeMs() { return responseTimeMs; }
    public void setResponseTimeMs(Integer responseTimeMs) { this.responseTimeMs = responseTimeMs; }

    public String getErrorMessage() { return errorMessage; }
    public void setErrorMessage(String errorMessage) { this.errorMessage = errorMessage; }

    public Boolean getValidationPassed() { return validationPassed; }
    public void setValidationPassed(Boolean validationPassed) { this.validationPassed = validationPassed; }

    public LocalDateTime getCheckedAt() { return checkedAt; }
    public void setCheckedAt(LocalDateTime checkedAt) { this.checkedAt = checkedAt; }
}
