package com.apisentinel.dto.dashboard;

import java.util.List;

public class PerformanceOverviewDto {
    private String timeRange;
    private List<DataPoint> points;

    public PerformanceOverviewDto() {}

    public PerformanceOverviewDto(String timeRange, List<DataPoint> points) {
        this.timeRange = timeRange;
        this.points = points;
    }

    public static PerformanceOverviewDtoBuilder builder() {
        return new PerformanceOverviewDtoBuilder();
    }

    public static class PerformanceOverviewDtoBuilder {
        private String timeRange;
        private List<DataPoint> points;

        public PerformanceOverviewDtoBuilder timeRange(String timeRange) { this.timeRange = timeRange; return this; }
        public PerformanceOverviewDtoBuilder points(List<DataPoint> points) { this.points = points; return this; }
        public PerformanceOverviewDto build() {
            return new PerformanceOverviewDto(timeRange, points);
        }
    }

    public static class DataPoint {
        private String timestamp;
        private int avgResponseTimeMs;
        private int operationalCount;
        private int errorCount;

        public DataPoint() {}

        public DataPoint(String timestamp, int avgResponseTimeMs, int operationalCount, int errorCount) {
            this.timestamp = timestamp;
            this.avgResponseTimeMs = avgResponseTimeMs;
            this.operationalCount = operationalCount;
            this.errorCount = errorCount;
        }

        public String getTimestamp() { return timestamp; }
        public void setTimestamp(String timestamp) { this.timestamp = timestamp; }

        public int getAvgResponseTimeMs() { return avgResponseTimeMs; }
        public void setAvgResponseTimeMs(int avgResponseTimeMs) { this.avgResponseTimeMs = avgResponseTimeMs; }

        public int getOperationalCount() { return operationalCount; }
        public void setOperationalCount(int operationalCount) { this.operationalCount = operationalCount; }

        public int getErrorCount() { return errorCount; }
        public void setErrorCount(int errorCount) { this.errorCount = errorCount; }
    }

    public String getTimeRange() { return timeRange; }
    public void setTimeRange(String timeRange) { this.timeRange = timeRange; }

    public List<DataPoint> getPoints() { return points; }
    public void setPoints(List<DataPoint> points) { this.points = points; }
}
