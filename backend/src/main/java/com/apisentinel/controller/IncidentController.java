package com.apisentinel.controller;

import com.apisentinel.dto.ai.AiAnalysisResponse;
import com.apisentinel.dto.auth.UserProfileDto;
import com.apisentinel.dto.incident.*;
import com.apisentinel.entity.IncidentSeverity;
import com.apisentinel.entity.IncidentStatus;
import com.apisentinel.service.AiAnalysisService;
import com.apisentinel.service.IncidentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/incidents")
@Tag(name = "Incidents", description = "Endpoints for investigating, acknowledging, and resolving incidents")
public class IncidentController {

    private final IncidentService incidentService;
    private final AiAnalysisService aiAnalysisService;

    public IncidentController(IncidentService incidentService, AiAnalysisService aiAnalysisService) {
        this.incidentService = incidentService;
        this.aiAnalysisService = aiAnalysisService;
    }

    @GetMapping
    @Operation(summary = "List incidents with optional status, severity, and keyword filtering")
    public ResponseEntity<List<IncidentResponse>> getIncidents(
            @RequestParam(required = false) IncidentStatus status,
            @RequestParam(required = false) IncidentSeverity severity,
            @RequestParam(required = false) String search
    ) {
        return ResponseEntity.ok(incidentService.getIncidents(status, severity, search));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get full incident details with timeline audit and comments")
    public ResponseEntity<IncidentDetailResponse> getIncidentById(@PathVariable UUID id) {
        return ResponseEntity.ok(incidentService.getIncidentDetails(id));
    }

    @PostMapping("/{id}/acknowledge")
    @Operation(summary = "Acknowledge an open incident")
    public ResponseEntity<IncidentResponse> acknowledgeIncident(@PathVariable UUID id) {
        return ResponseEntity.ok(incidentService.acknowledgeIncident(id));
    }

    @PostMapping("/{id}/investigate")
    @Operation(summary = "Start active investigation on an incident")
    public ResponseEntity<IncidentResponse> startInvestigation(@PathVariable UUID id) {
        return ResponseEntity.ok(incidentService.startInvestigation(id));
    }

    @PostMapping("/{id}/resolve")
    @Operation(summary = "Resolve an incident with a resolution note")
    public ResponseEntity<IncidentResponse> resolveIncident(
            @PathVariable UUID id,
            @Valid @RequestBody ResolveIncidentRequest request
    ) {
        return ResponseEntity.ok(incidentService.resolveIncident(id, request.getResolutionNote()));
    }

    @PatchMapping("/{id}/assign")
    @Operation(summary = "Assign an on-call developer to an incident")
    public ResponseEntity<IncidentResponse> assignDeveloper(
            @PathVariable UUID id,
            @Valid @RequestBody AssignDeveloperRequest request
    ) {
        return ResponseEntity.ok(incidentService.assignDeveloper(id, request.getUserId()));
    }

    @GetMapping("/{id}/comments")
    @Operation(summary = "Get all comments for an incident")
    public ResponseEntity<List<IncidentCommentDto>> getComments(@PathVariable UUID id) {
        return ResponseEntity.ok(incidentService.getComments(id));
    }

    @PostMapping("/{id}/comments")
    @Operation(summary = "Add a new comment or investigation note to an incident")
    public ResponseEntity<IncidentCommentDto> addComment(
            @PathVariable UUID id,
            @Valid @RequestBody CreateCommentRequest request
    ) {
        return ResponseEntity.ok(incidentService.addComment(id, request.getComment()));
    }

    @GetMapping("/{id}/timeline")
    @Operation(summary = "Get immutable timestamped audit timeline for an incident")
    public ResponseEntity<List<IncidentTimelineDto>> getTimeline(@PathVariable UUID id) {
        return ResponseEntity.ok(incidentService.getTimeline(id));
    }

    @GetMapping("/developers")
    @Operation(summary = "Get all team developers for assignment dropdowns")
    public ResponseEntity<List<UserProfileDto>> getDevelopers() {
        return ResponseEntity.ok(incidentService.getDevelopers());
    }

    @GetMapping("/{id}/ai-analysis")
    @Operation(summary = "Get cached AI Root Cause Analysis for an incident if available")
    public ResponseEntity<AiAnalysisResponse> getAiAnalysis(@PathVariable UUID id) {
        AiAnalysisResponse cached = aiAnalysisService.getCachedAnalysis(id);
        if (cached == null) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(cached);
    }

    @PostMapping("/{id}/ai-analysis")
    @Operation(summary = "Generate or refresh AI Root Cause Analysis using Gemini")
    public ResponseEntity<AiAnalysisResponse> generateAiAnalysis(@PathVariable UUID id) {
        return ResponseEntity.ok(aiAnalysisService.generateAnalysis(id));
    }
}
