package com.apisentinel.dto.auth;

import java.util.UUID;

public class UserProfileDto {
    private UUID id;
    private String fullName;
    private String email;
    private String role;
    private UUID organizationId;
    private String organizationName;

    public UserProfileDto() {}

    public UserProfileDto(UUID id, String fullName, String email, String role, UUID organizationId, String organizationName) {
        this.id = id;
        this.fullName = fullName;
        this.email = email;
        this.role = role;
        this.organizationId = organizationId;
        this.organizationName = organizationName;
    }

    public static UserProfileDtoBuilder builder() {
        return new UserProfileDtoBuilder();
    }

    public static class UserProfileDtoBuilder {
        private UUID id;
        private String fullName;
        private String email;
        private String role;
        private UUID organizationId;
        private String organizationName;

        public UserProfileDtoBuilder id(UUID id) { this.id = id; return this; }
        public UserProfileDtoBuilder fullName(String fullName) { this.fullName = fullName; return this; }
        public UserProfileDtoBuilder email(String email) { this.email = email; return this; }
        public UserProfileDtoBuilder role(String role) { this.role = role; return this; }
        public UserProfileDtoBuilder organizationId(UUID organizationId) { this.organizationId = organizationId; return this; }
        public UserProfileDtoBuilder organizationName(String organizationName) { this.organizationName = organizationName; return this; }
        public UserProfileDto build() {
            return new UserProfileDto(id, fullName, email, role, organizationId, organizationName);
        }
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public UUID getOrganizationId() { return organizationId; }
    public void setOrganizationId(UUID organizationId) { this.organizationId = organizationId; }

    public String getOrganizationName() { return organizationName; }
    public void setOrganizationName(String organizationName) { this.organizationName = organizationName; }
}
