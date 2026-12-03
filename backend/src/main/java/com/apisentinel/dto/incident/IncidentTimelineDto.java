package com.apisentinel.dto.incident;

import java.time.LocalDateTime;
import java.util.UUID;

public class IncidentTimelineDto {
    private UUID id;
    private String eventType;
    private String description;
    private String performedBy;
    private LocalDateTime createdAt;

    public IncidentTimelineDto() {}

    public IncidentTimelineDto(UUID id, String eventType, String description, String performedBy, LocalDateTime createdAt) {
        this.id = id;
        this.eventType = eventType;
        this.description = description;
        this.performedBy = performedBy;
        this.createdAt = createdAt;
    }

    public static IncidentTimelineDtoBuilder builder() {
        return new IncidentTimelineDtoBuilder();
    }

    public static class IncidentTimelineDtoBuilder {
        private UUID id;
        private String eventType;
        private String description;
        private String performedBy;
        private LocalDateTime createdAt;

        public IncidentTimelineDtoBuilder id(UUID id) { this.id = id; return this; }
        public IncidentTimelineDtoBuilder eventType(String eventType) { this.eventType = eventType; return this; }
        public IncidentTimelineDtoBuilder description(String description) { this.description = description; return this; }
        public IncidentTimelineDtoBuilder performedBy(String performedBy) { this.performedBy = performedBy; return this; }
        public IncidentTimelineDtoBuilder createdAt(LocalDateTime createdAt) { this.createdAt = createdAt; return this; }

        public IncidentTimelineDto build() {
            return new IncidentTimelineDto(id, eventType, description, performedBy, createdAt);
        }
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public String getEventType() { return eventType; }
    public void setEventType(String eventType) { this.eventType = eventType; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getPerformedBy() { return performedBy; }
    public void setPerformedBy(String performedBy) { this.performedBy = performedBy; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
