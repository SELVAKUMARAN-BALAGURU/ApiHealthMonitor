package com.apisentinel.dto.settings;

public class MonitoringPreferencesDto {
    private Integer defaultIntervalSeconds;
    private Integer defaultTimeoutSeconds;
    private Integer defaultLatencyThreshold;

    public MonitoringPreferencesDto() {}

    public MonitoringPreferencesDto(Integer defaultIntervalSeconds, Integer defaultTimeoutSeconds, Integer defaultLatencyThreshold) {
        this.defaultIntervalSeconds = defaultIntervalSeconds;
        this.defaultTimeoutSeconds = defaultTimeoutSeconds;
        this.defaultLatencyThreshold = defaultLatencyThreshold;
    }

    public static MonitoringPreferencesDtoBuilder builder() {
        return new MonitoringPreferencesDtoBuilder();
    }

    public static class MonitoringPreferencesDtoBuilder {
        private Integer defaultIntervalSeconds;
        private Integer defaultTimeoutSeconds;
        private Integer defaultLatencyThreshold;

        public MonitoringPreferencesDtoBuilder defaultIntervalSeconds(Integer defaultIntervalSeconds) { this.defaultIntervalSeconds = defaultIntervalSeconds; return this; }
        public MonitoringPreferencesDtoBuilder defaultTimeoutSeconds(Integer defaultTimeoutSeconds) { this.defaultTimeoutSeconds = defaultTimeoutSeconds; return this; }
        public MonitoringPreferencesDtoBuilder defaultLatencyThreshold(Integer defaultLatencyThreshold) { this.defaultLatencyThreshold = defaultLatencyThreshold; return this; }
        public MonitoringPreferencesDto build() {
            return new MonitoringPreferencesDto(defaultIntervalSeconds, defaultTimeoutSeconds, defaultLatencyThreshold);
        }
    }

    public Integer getDefaultIntervalSeconds() { return defaultIntervalSeconds; }
    public void setDefaultIntervalSeconds(Integer defaultIntervalSeconds) { this.defaultIntervalSeconds = defaultIntervalSeconds; }

    public Integer getDefaultTimeoutSeconds() { return defaultTimeoutSeconds; }
    public void setDefaultTimeoutSeconds(Integer defaultTimeoutSeconds) { this.defaultTimeoutSeconds = defaultTimeoutSeconds; }

    public Integer getDefaultLatencyThreshold() { return defaultLatencyThreshold; }
    public void setDefaultLatencyThreshold(Integer defaultLatencyThreshold) { this.defaultLatencyThreshold = defaultLatencyThreshold; }
}
