package com.apisentinel.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Caches the AI-generated root cause analysis for an incident.
 * One analysis per incident — re-generating replaces the previous result.
 */
@Entity
@Table(name = "ai_analyses")
public class AiAnalysis {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "incident_id", nullable = false, unique = true)
    private Incident incident;

    /** Short, human-readable explanation of the most likely root cause. */
    @Column(nullable = false, columnDefinition = "TEXT")
    private String likelyCause;

    /** HIGH / MEDIUM / LOW */
    @Column(nullable = false, length = 10)
    private String confidence;

    /** NETWORK / SERVER / TIMEOUT / AUTH / RATE_LIMIT / DATABASE / DEPLOY / DNS / SSL / UNKNOWN */
    @Column(nullable = false, length = 20)
    private String causeCategory;

    /** JSON array of step strings stored as text */
    @Column(nullable = false, columnDefinition = "TEXT")
    private String troubleshootingStepsJson;

    /** JSON array of prevention tip strings */
    @Column(columnDefinition = "TEXT")
    private String preventionTipsJson;

    /** Human-readable estimate, e.g. "15-30 minutes" */
    @Column(length = 100)
    private String estimatedResolutionTime;

    /** Full raw response from Gemini (for debugging/audit) */
    @Column(columnDefinition = "TEXT")
    private String rawGeminiResponse;

    @Column(nullable = false)
    private LocalDateTime generatedAt;

    public AiAnalysis() {}

    @PrePersist
    protected void onCreate() {
        if (generatedAt == null) {
            generatedAt = LocalDateTime.now();
        }
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public Incident getIncident() { return incident; }
    public void setIncident(Incident incident) { this.incident = incident; }

    public String getLikelyCause() { return likelyCause; }
    public void setLikelyCause(String likelyCause) { this.likelyCause = likelyCause; }

    public String getConfidence() { return confidence; }
    public void setConfidence(String confidence) { this.confidence = confidence; }

    public String getCauseCategory() { return causeCategory; }
    public void setCauseCategory(String causeCategory) { this.causeCategory = causeCategory; }

    public String getTroubleshootingStepsJson() { return troubleshootingStepsJson; }
    public void setTroubleshootingStepsJson(String troubleshootingStepsJson) { this.troubleshootingStepsJson = troubleshootingStepsJson; }

    public String getPreventionTipsJson() { return preventionTipsJson; }
    public void setPreventionTipsJson(String preventionTipsJson) { this.preventionTipsJson = preventionTipsJson; }

    public String getEstimatedResolutionTime() { return estimatedResolutionTime; }
    public void setEstimatedResolutionTime(String estimatedResolutionTime) { this.estimatedResolutionTime = estimatedResolutionTime; }

    public String getRawGeminiResponse() { return rawGeminiResponse; }
    public void setRawGeminiResponse(String rawGeminiResponse) { this.rawGeminiResponse = rawGeminiResponse; }

    public LocalDateTime getGeneratedAt() { return generatedAt; }
    public void setGeneratedAt(LocalDateTime generatedAt) { this.generatedAt = generatedAt; }
}

