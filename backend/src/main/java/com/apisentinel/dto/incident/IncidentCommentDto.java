package com.apisentinel.dto.incident;

import java.time.LocalDateTime;
import java.util.UUID;

public class IncidentCommentDto {
    private UUID id;
    private UUID userId;
    private String userName;
    private String comment;
    private LocalDateTime createdAt;

    public IncidentCommentDto() {}

    public IncidentCommentDto(UUID id, UUID userId, String userName, String comment, LocalDateTime createdAt) {
        this.id = id;
        this.userId = userId;
        this.userName = userName;
        this.comment = comment;
        this.createdAt = createdAt;
    }

    public static IncidentCommentDtoBuilder builder() {
        return new IncidentCommentDtoBuilder();
    }

    public static class IncidentCommentDtoBuilder {
        private UUID id;
        private UUID userId;
        private String userName;
        private String comment;
        private LocalDateTime createdAt;

        public IncidentCommentDtoBuilder id(UUID id) { this.id = id; return this; }
        public IncidentCommentDtoBuilder userId(UUID userId) { this.userId = userId; return this; }
        public IncidentCommentDtoBuilder userName(String userName) { this.userName = userName; return this; }
        public IncidentCommentDtoBuilder comment(String comment) { this.comment = comment; return this; }
        public IncidentCommentDtoBuilder createdAt(LocalDateTime createdAt) { this.createdAt = createdAt; return this; }

        public IncidentCommentDto build() {
            return new IncidentCommentDto(id, userId, userName, comment, createdAt);
        }
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public UUID getUserId() { return userId; }
    public void setUserId(UUID id) { this.userId = id; }

    public String getUserName() { return userName; }
    public void setUserName(String userName) { this.userName = userName; }

    public String getComment() { return comment; }
    public void setComment(String comment) { this.comment = comment; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
