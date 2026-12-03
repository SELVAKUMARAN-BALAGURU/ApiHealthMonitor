package com.apisentinel.dto.monitor;

import java.util.List;

public class MonitorAnalyticsDto {
    private Double uptimePercentage;
    private Double averageResponseTime;
    private Integer minResponseTime;
    private Integer maxResponseTime;
    private Long totalChecks;
    private Long failedChecks;
    private Double errorRate;
    private Long downtimeMinutes;
    private Integer p95ResponseTime;
    private Long mttdSeconds;
    private Long mttrSeconds;
    private List<HistoryPointDto> historyPoints;

    public MonitorAnalyticsDto() {}

    public MonitorAnalyticsDto(Double uptimePercentage, Double averageResponseTime, Integer minResponseTime,
                               Integer maxResponseTime, Long totalChecks, Long failedChecks, Double errorRate,
                               Long downtimeMinutes, Integer p95ResponseTime, Long mttdSeconds, Long mttrSeconds,
                               List<HistoryPointDto> historyPoints) {
        this.uptimePercentage = uptimePercentage;
        this.averageResponseTime = averageResponseTime;
        this.minResponseTime = minResponseTime;
        this.maxResponseTime = maxResponseTime;
        this.totalChecks = totalChecks;
        this.failedChecks = failedChecks;
        this.errorRate = errorRate;
        this.downtimeMinutes = downtimeMinutes;
        this.p95ResponseTime = p95ResponseTime;
        this.mttdSeconds = mttdSeconds;
        this.mttrSeconds = mttrSeconds;
        this.historyPoints = historyPoints;
    }

    public static MonitorAnalyticsDtoBuilder builder() {
        return new MonitorAnalyticsDtoBuilder();
    }

    public static class MonitorAnalyticsDtoBuilder {
        private Double uptimePercentage;
        private Double averageResponseTime;
        private Integer minResponseTime;
        private Integer maxResponseTime;
        private Long totalChecks;
        private Long failedChecks;
        private Double errorRate;
        private Long downtimeMinutes;
        private Integer p95ResponseTime;
        private Long mttdSeconds;
        private Long mttrSeconds;
        private List<HistoryPointDto> historyPoints;

        public MonitorAnalyticsDtoBuilder uptimePercentage(Double uptimePercentage) { this.uptimePercentage = uptimePercentage; return this; }
        public MonitorAnalyticsDtoBuilder averageResponseTime(Double averageResponseTime) { this.averageResponseTime = averageResponseTime; return this; }
        public MonitorAnalyticsDtoBuilder minResponseTime(Integer minResponseTime) { this.minResponseTime = minResponseTime; return this; }
        public MonitorAnalyticsDtoBuilder maxResponseTime(Integer maxResponseTime) { this.maxResponseTime = maxResponseTime; return this; }
        public MonitorAnalyticsDtoBuilder totalChecks(Long totalChecks) { this.totalChecks = totalChecks; return this; }
        public MonitorAnalyticsDtoBuilder failedChecks(Long failedChecks) { this.failedChecks = failedChecks; return this; }
        public MonitorAnalyticsDtoBuilder errorRate(Double errorRate) { this.errorRate = errorRate; return this; }
        public MonitorAnalyticsDtoBuilder downtimeMinutes(Long downtimeMinutes) { this.downtimeMinutes = downtimeMinutes; return this; }
        public MonitorAnalyticsDtoBuilder p95ResponseTime(Integer p95ResponseTime) { this.p95ResponseTime = p95ResponseTime; return this; }
        public MonitorAnalyticsDtoBuilder mttdSeconds(Long mttdSeconds) { this.mttdSeconds = mttdSeconds; return this; }
        public MonitorAnalyticsDtoBuilder mttrSeconds(Long mttrSeconds) { this.mttrSeconds = mttrSeconds; return this; }
        public MonitorAnalyticsDtoBuilder historyPoints(List<HistoryPointDto> historyPoints) { this.historyPoints = historyPoints; return this; }

        public MonitorAnalyticsDto build() {
            return new MonitorAnalyticsDto(uptimePercentage, averageResponseTime, minResponseTime, maxResponseTime,
                    totalChecks, failedChecks, errorRate, downtimeMinutes, p95ResponseTime, mttdSeconds, mttrSeconds, historyPoints);
        }
    }

    public static class HistoryPointDto {
        private String timestamp;
        private Integer responseTimeMs;
        private String status;
        private Integer statusCode;

        public HistoryPointDto() {}

        public HistoryPointDto(String timestamp, Integer responseTimeMs, String status, Integer statusCode) {
            this.timestamp = timestamp;
            this.responseTimeMs = responseTimeMs;
            this.status = status;
            this.statusCode = statusCode;
        }

        public String getTimestamp() { return timestamp; }
        public void setTimestamp(String timestamp) { this.timestamp = timestamp; }

        public Integer getResponseTimeMs() { return responseTimeMs; }
        public void setResponseTimeMs(Integer responseTimeMs) { this.responseTimeMs = responseTimeMs; }

        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }

        public Integer getStatusCode() { return statusCode; }
        public void setStatusCode(Integer statusCode) { this.statusCode = statusCode; }
    }

    public Double getUptimePercentage() { return uptimePercentage; }
    public void setUptimePercentage(Double uptimePercentage) { this.uptimePercentage = uptimePercentage; }

    public Double getAverageResponseTime() { return averageResponseTime; }
    public void setAverageResponseTime(Double averageResponseTime) { this.averageResponseTime = averageResponseTime; }

    public Integer getMinResponseTime() { return minResponseTime; }
    public void setMinResponseTime(Integer minResponseTime) { this.minResponseTime = minResponseTime; }

    public Integer getMaxResponseTime() { return maxResponseTime; }
    public void setMaxResponseTime(Integer maxResponseTime) { this.maxResponseTime = maxResponseTime; }

    public Long getTotalChecks() { return totalChecks; }
    public void setTotalChecks(Long totalChecks) { this.totalChecks = totalChecks; }

    public Long getFailedChecks() { return failedChecks; }
    public void setFailedChecks(Long failedChecks) { this.failedChecks = failedChecks; }

    public Double getErrorRate() { return errorRate; }
    public void setErrorRate(Double errorRate) { this.errorRate = errorRate; }

    public Long getDowntimeMinutes() { return downtimeMinutes; }
    public void setDowntimeMinutes(Long downtimeMinutes) { this.downtimeMinutes = downtimeMinutes; }

    public Integer getP95ResponseTime() { return p95ResponseTime; }
    public void setP95ResponseTime(Integer p95ResponseTime) { this.p95ResponseTime = p95ResponseTime; }

    public Long getMttdSeconds() { return mttdSeconds; }
    public void setMttdSeconds(Long mttdSeconds) { this.mttdSeconds = mttdSeconds; }

    public Long getMttrSeconds() { return mttrSeconds; }
    public void setMttrSeconds(Long mttrSeconds) { this.mttrSeconds = mttrSeconds; }

    public List<HistoryPointDto> getHistoryPoints() { return historyPoints; }
    public void setHistoryPoints(List<HistoryPointDto> historyPoints) { this.historyPoints = historyPoints; }
}
