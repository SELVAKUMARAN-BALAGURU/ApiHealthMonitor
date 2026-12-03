package com.apisentinel.dto.ai;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Response DTO returned to the frontend for the AI Root Cause Analysis.
 */
public class AiAnalysisResponse {

    private String incidentId;
    private String likelyCause;
    private String confidence;          // HIGH / MEDIUM / LOW
    private String causeCategory;       // NETWORK / SERVER / TIMEOUT / AUTH / RATE_LIMIT / DATABASE / DEPLOY / DNS / SSL / UNKNOWN
    private List<String> troubleshootingSteps;
    private List<String> preventionTips;
    private String estimatedResolutionTime;
    private LocalDateTime generatedAt;
    private boolean cached;

    public AiAnalysisResponse() {}

    public AiAnalysisResponse(String incidentId, String likelyCause, String confidence,
                               String causeCategory, List<String> troubleshootingSteps,
                               List<String> preventionTips, String estimatedResolutionTime,
                               LocalDateTime generatedAt, boolean cached) {
        this.incidentId = incidentId;
        this.likelyCause = likelyCause;
        this.confidence = confidence;
        this.causeCategory = causeCategory;
        this.troubleshootingSteps = troubleshootingSteps;
        this.preventionTips = preventionTips;
        this.estimatedResolutionTime = estimatedResolutionTime;
        this.generatedAt = generatedAt;
        this.cached = cached;
    }

    public String getIncidentId() { return incidentId; }
    public void setIncidentId(String incidentId) { this.incidentId = incidentId; }

    public String getLikelyCause() { return likelyCause; }
    public void setLikelyCause(String likelyCause) { this.likelyCause = likelyCause; }

    public String getConfidence() { return confidence; }
    public void setConfidence(String confidence) { this.confidence = confidence; }

    public String getCauseCategory() { return causeCategory; }
    public void setCauseCategory(String causeCategory) { this.causeCategory = causeCategory; }

    public List<String> getTroubleshootingSteps() { return troubleshootingSteps; }
    public void setTroubleshootingSteps(List<String> troubleshootingSteps) { this.troubleshootingSteps = troubleshootingSteps; }

    public List<String> getPreventionTips() { return preventionTips; }
    public void setPreventionTips(List<String> preventionTips) { this.preventionTips = preventionTips; }

    public String getEstimatedResolutionTime() { return estimatedResolutionTime; }
    public void setEstimatedResolutionTime(String estimatedResolutionTime) { this.estimatedResolutionTime = estimatedResolutionTime; }

    public LocalDateTime getGeneratedAt() { return generatedAt; }
    public void setGeneratedAt(LocalDateTime generatedAt) { this.generatedAt = generatedAt; }

    public boolean isCached() { return cached; }
    public void setCached(boolean cached) { this.cached = cached; }
}

