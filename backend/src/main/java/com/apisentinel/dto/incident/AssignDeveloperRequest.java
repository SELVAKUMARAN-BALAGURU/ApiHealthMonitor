package com.apisentinel.dto.incident;

import jakarta.validation.constraints.NotNull;
import java.util.UUID;

public class AssignDeveloperRequest {
    @NotNull(message = "User ID is required")
    private UUID userId;

    public AssignDeveloperRequest() {}
    public AssignDeveloperRequest(UUID userId) { this.userId = userId; }

    public UUID getUserId() { return userId; }
    public void setUserId(UUID userId) { this.userId = userId; }
}
