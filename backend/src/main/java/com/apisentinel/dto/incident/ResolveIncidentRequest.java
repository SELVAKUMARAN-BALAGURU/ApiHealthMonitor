package com.apisentinel.dto.incident;

import jakarta.validation.constraints.NotBlank;

public class ResolveIncidentRequest {
    @NotBlank(message = "Resolution note is required")
    private String resolutionNote;

    public ResolveIncidentRequest() {}
    public ResolveIncidentRequest(String resolutionNote) { this.resolutionNote = resolutionNote; }

    public String getResolutionNote() { return resolutionNote; }
    public void setResolutionNote(String resolutionNote) { this.resolutionNote = resolutionNote; }
}
