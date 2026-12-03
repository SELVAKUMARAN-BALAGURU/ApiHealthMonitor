package com.apisentinel.dto.dashboard;

public class DashboardSummaryDto {
    private long totalApis;
    private long operationalApis;
    private long degradedApis;
    private long downApis;
    private double overallUptime;
    private long openIncidents;
    private long criticalIncidents;
    private int avgResponseTimeMs;

    public DashboardSummaryDto() {}

    public DashboardSummaryDto(long totalApis, long operationalApis, long degradedApis, long downApis,
                               double overallUptime, long openIncidents, long criticalIncidents, int avgResponseTimeMs) {
        this.totalApis = totalApis;
        this.operationalApis = operationalApis;
        this.degradedApis = degradedApis;
        this.downApis = downApis;
        this.overallUptime = overallUptime;
        this.openIncidents = openIncidents;
        this.criticalIncidents = criticalIncidents;
        this.avgResponseTimeMs = avgResponseTimeMs;
    }

    public static DashboardSummaryDtoBuilder builder() {
        return new DashboardSummaryDtoBuilder();
    }

    public static class DashboardSummaryDtoBuilder {
        private long totalApis;
        private long operationalApis;
        private long degradedApis;
        private long downApis;
        private double overallUptime;
        private long openIncidents;
        private long criticalIncidents;
        private int avgResponseTimeMs;

        public DashboardSummaryDtoBuilder totalApis(long totalApis) { this.totalApis = totalApis; return this; }
        public DashboardSummaryDtoBuilder operationalApis(long operationalApis) { this.operationalApis = operationalApis; return this; }
        public DashboardSummaryDtoBuilder degradedApis(long degradedApis) { this.degradedApis = degradedApis; return this; }
        public DashboardSummaryDtoBuilder downApis(long downApis) { this.downApis = downApis; return this; }
        public DashboardSummaryDtoBuilder overallUptime(double overallUptime) { this.overallUptime = overallUptime; return this; }
        public DashboardSummaryDtoBuilder openIncidents(long openIncidents) { this.openIncidents = openIncidents; return this; }
        public DashboardSummaryDtoBuilder criticalIncidents(long criticalIncidents) { this.criticalIncidents = criticalIncidents; return this; }
        public DashboardSummaryDtoBuilder avgResponseTimeMs(int avgResponseTimeMs) { this.avgResponseTimeMs = avgResponseTimeMs; return this; }

        public DashboardSummaryDto build() {
            return new DashboardSummaryDto(totalApis, operationalApis, degradedApis, downApis, overallUptime, openIncidents, criticalIncidents, avgResponseTimeMs);
        }
    }

    public long getTotalApis() { return totalApis; }
    public void setTotalApis(long totalApis) { this.totalApis = totalApis; }

    public long getOperationalApis() { return operationalApis; }
    public void setOperationalApis(long operationalApis) { this.operationalApis = operationalApis; }

    public long getDegradedApis() { return degradedApis; }
    public void setDegradedApis(long degradedApis) { this.degradedApis = degradedApis; }

    public long getDownApis() { return downApis; }
    public void setDownApis(long downApis) { this.downApis = downApis; }

    public double getOverallUptime() { return overallUptime; }
    public void setOverallUptime(double overallUptime) { this.overallUptime = overallUptime; }

    public long getOpenIncidents() { return openIncidents; }
    public void setOpenIncidents(long openIncidents) { this.openIncidents = openIncidents; }

    public long getCriticalIncidents() { return criticalIncidents; }
    public void setCriticalIncidents(long criticalIncidents) { this.criticalIncidents = criticalIncidents; }

    public int getAvgResponseTimeMs() { return avgResponseTimeMs; }
    public void setAvgResponseTimeMs(int avgResponseTimeMs) { this.avgResponseTimeMs = avgResponseTimeMs; }
}
