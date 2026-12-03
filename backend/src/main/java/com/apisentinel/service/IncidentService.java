package com.apisentinel.service;

import com.apisentinel.dto.auth.UserProfileDto;
import com.apisentinel.dto.incident.*;
import com.apisentinel.entity.*;
import com.apisentinel.exception.BadRequestException;
import com.apisentinel.exception.ResourceNotFoundException;
import com.apisentinel.repository.IncidentCommentRepository;
import com.apisentinel.repository.IncidentEventRepository;
import com.apisentinel.repository.IncidentRepository;
import com.apisentinel.repository.UserRepository;
import com.apisentinel.security.SecurityUtils;
import com.apisentinel.websocket.WebSocketService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class IncidentService {

    private static final Logger log = LoggerFactory.getLogger(IncidentService.class);

    private final IncidentRepository incidentRepository;
    private final IncidentCommentRepository commentRepository;
    private final IncidentEventRepository eventRepository;
    private final UserRepository userRepository;
    private final SecurityUtils securityUtils;
    private final NotificationService notificationService;
    private final WebSocketService webSocketService;

    public IncidentService(IncidentRepository incidentRepository,
                           IncidentCommentRepository commentRepository,
                           IncidentEventRepository eventRepository,
                           UserRepository userRepository,
                           SecurityUtils securityUtils,
                           NotificationService notificationService,
                           WebSocketService webSocketService) {
        this.incidentRepository = incidentRepository;
        this.commentRepository = commentRepository;
        this.eventRepository = eventRepository;
        this.userRepository = userRepository;
        this.securityUtils = securityUtils;
        this.notificationService = notificationService;
        this.webSocketService = webSocketService;
    }

    @Transactional(readOnly = true)
    public List<IncidentResponse> getIncidents(IncidentStatus status, IncidentSeverity severity, String keyword) {
        UUID orgId = securityUtils.getCurrentOrganizationId();
        String kw = (keyword != null && !keyword.isBlank()) ? keyword.trim().toLowerCase() : null;
        return incidentRepository.findByApiOrganizationIdOrderByCreatedAtDesc(orgId).stream()
                .filter(i -> status == null || i.getStatus() == status)
                .filter(i -> severity == null || i.getSeverity() == severity)
                .filter(i -> kw == null
                        || (i.getTitle() != null && i.getTitle().toLowerCase().contains(kw))
                        || (i.getApi() != null && i.getApi().getName() != null
                                && i.getApi().getName().toLowerCase().contains(kw)))
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public IncidentDetailResponse getIncidentDetails(UUID id) {
        UUID orgId = securityUtils.getCurrentOrganizationId();
        Incident incident = incidentRepository.findByIdAndApiOrganizationId(id, orgId)
                .orElseThrow(() -> new ResourceNotFoundException("Incident not found"));

        List<IncidentTimelineDto> timeline = eventRepository.findByIncidentIdOrderByCreatedAtAsc(incident.getId())
                .stream()
                .map(e -> IncidentTimelineDto.builder()
                        .id(e.getId())
                        .eventType(e.getEventType())
                        .description(e.getDescription())
                        .performedBy(e.getPerformedBy())
                        .createdAt(e.getCreatedAt())
                        .build())
                .collect(Collectors.toList());

        List<IncidentCommentDto> comments = commentRepository.findByIncidentIdOrderByCreatedAtDesc(incident.getId())
                .stream()
                .map(c -> IncidentCommentDto.builder()
                        .id(c.getId())
                        .userId(c.getUser().getId())
                        .userName(c.getUser().getFullName())
                        .comment(c.getComment())
                        .createdAt(c.getCreatedAt())
                        .build())
                .collect(Collectors.toList());

        return IncidentDetailResponse.builder()
                .id(incident.getId())
                .incidentCode(incident.getIncidentCode())
                .apiId(incident.getApi().getId())
                .apiName(incident.getApi().getName())
                .apiEndpoint(incident.getApi().getEndpointUrl())
                .httpMethod(incident.getApi().getHttpMethod().name())
                .expectedStatus(incident.getApi().getExpectedStatus())
                .actualStatus(null)
                .errorMessage(incident.getDescription())
                .responseTimeMs(incident.getApi().getLastResponseTimeMs())
                .title(incident.getTitle())
                .description(incident.getDescription())
                .severity(incident.getSeverity())
                .status(incident.getStatus())
                .assignedUserId(incident.getAssignedUser() != null ? incident.getAssignedUser().getId() : null)
                .assignedUserName(incident.getAssignedUser() != null ? incident.getAssignedUser().getFullName() : "Unassigned")
                .createdAt(incident.getCreatedAt())
                .acknowledgedAt(incident.getAcknowledgedAt())
                .investigatingAt(incident.getInvestigatingAt())
                .resolvedAt(incident.getResolvedAt())
                .resolutionNote(incident.getResolutionNote())
                .timeline(timeline)
                .comments(comments)
                .build();
    }

    @Transactional
    public IncidentResponse acknowledgeIncident(UUID id) {
        UUID orgId = securityUtils.getCurrentOrganizationId();
        User currentUser = securityUtils.getCurrentUser();

        Incident incident = incidentRepository.findByIdAndApiOrganizationId(id, orgId)
                .orElseThrow(() -> new ResourceNotFoundException("Incident not found"));

        if (incident.getStatus() == IncidentStatus.RESOLVED) {
            throw new BadRequestException("Cannot acknowledge an already resolved incident");
        }

        incident.setStatus(IncidentStatus.ACKNOWLEDGED);
        incident.setAcknowledgedAt(LocalDateTime.now());
        if (incident.getAssignedUser() == null) {
            incident.setAssignedUser(currentUser);
        }

        Incident saved = incidentRepository.save(incident);

        recordEvent(saved, "INCIDENT_ACKNOWLEDGED", "Incident acknowledged by " + currentUser.getFullName(), currentUser.getFullName());
        webSocketService.broadcastIncidentUpdate(mapToResponse(saved));

        return mapToResponse(saved);
    }

    @Transactional
    public IncidentResponse startInvestigation(UUID id) {
        UUID orgId = securityUtils.getCurrentOrganizationId();
        User currentUser = securityUtils.getCurrentUser();

        Incident incident = incidentRepository.findByIdAndApiOrganizationId(id, orgId)
                .orElseThrow(() -> new ResourceNotFoundException("Incident not found"));

        if (incident.getStatus() == IncidentStatus.RESOLVED) {
            throw new BadRequestException("Cannot investigate an already resolved incident");
        }

        incident.setStatus(IncidentStatus.INVESTIGATING);
        incident.setInvestigatingAt(LocalDateTime.now());
        if (incident.getAssignedUser() == null) {
            incident.setAssignedUser(currentUser);
        }

        Incident saved = incidentRepository.save(incident);

        recordEvent(saved, "INVESTIGATION_STARTED", "Investigation initiated by " + currentUser.getFullName(), currentUser.getFullName());
        webSocketService.broadcastIncidentUpdate(mapToResponse(saved));

        return mapToResponse(saved);
    }

    @Transactional
    public IncidentResponse resolveIncident(UUID id, String resolutionNote) {
        UUID orgId = securityUtils.getCurrentOrganizationId();
        User currentUser = securityUtils.getCurrentUser();

        Incident incident = incidentRepository.findByIdAndApiOrganizationId(id, orgId)
                .orElseThrow(() -> new ResourceNotFoundException("Incident not found"));

        incident.setStatus(IncidentStatus.RESOLVED);
        incident.setResolvedAt(LocalDateTime.now());
        incident.setResolutionNote(resolutionNote);

        Incident saved = incidentRepository.save(incident);

        recordEvent(saved, "INCIDENT_RESOLVED", "Incident resolved: " + resolutionNote, currentUser.getFullName());
        notificationService.notifyIncidentResolved(saved);
        webSocketService.broadcastIncidentUpdate(mapToResponse(saved));

        return mapToResponse(saved);
    }

    @Transactional
    public IncidentResponse assignDeveloper(UUID id, UUID userId) {
        UUID orgId = securityUtils.getCurrentOrganizationId();
        User currentUser = securityUtils.getCurrentUser();

        Incident incident = incidentRepository.findByIdAndApiOrganizationId(id, orgId)
                .orElseThrow(() -> new ResourceNotFoundException("Incident not found"));

        User targetUser = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User to assign not found"));

        if (!targetUser.getOrganization().getId().equals(orgId)) {
            throw new BadRequestException("Cannot assign incident to a developer from another organization");
        }

        incident.setAssignedUser(targetUser);
        Incident saved = incidentRepository.save(incident);

        recordEvent(saved, "DEVELOPER_ASSIGNED", "Assigned to " + targetUser.getFullName() + " by " + currentUser.getFullName(), currentUser.getFullName());
        webSocketService.broadcastIncidentUpdate(mapToResponse(saved));

        return mapToResponse(saved);
    }

    @Transactional
    public IncidentCommentDto addComment(UUID id, String commentText) {
        UUID orgId = securityUtils.getCurrentOrganizationId();
        User currentUser = securityUtils.getCurrentUser();

        Incident incident = incidentRepository.findByIdAndApiOrganizationId(id, orgId)
                .orElseThrow(() -> new ResourceNotFoundException("Incident not found"));

        IncidentComment comment = new IncidentComment();
        comment.setIncident(incident);
        comment.setUser(currentUser);
        comment.setComment(commentText);
        comment.setCreatedAt(LocalDateTime.now());

        IncidentComment saved = commentRepository.save(comment);

        return IncidentCommentDto.builder()
                .id(saved.getId())
                .userId(currentUser.getId())
                .userName(currentUser.getFullName())
                .comment(saved.getComment())
                .createdAt(saved.getCreatedAt())
                .build();
    }

    @Transactional(readOnly = true)
    public List<IncidentCommentDto> getComments(UUID id) {
        UUID orgId = securityUtils.getCurrentOrganizationId();
        incidentRepository.findByIdAndApiOrganizationId(id, orgId)
                .orElseThrow(() -> new ResourceNotFoundException("Incident not found"));

        return commentRepository.findByIncidentIdOrderByCreatedAtDesc(id)
                .stream()
                .map(c -> IncidentCommentDto.builder()
                        .id(c.getId())
                        .userId(c.getUser().getId())
                        .userName(c.getUser().getFullName())
                        .comment(c.getComment())
                        .createdAt(c.getCreatedAt())
                        .build())
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<IncidentTimelineDto> getTimeline(UUID id) {
        UUID orgId = securityUtils.getCurrentOrganizationId();
        incidentRepository.findByIdAndApiOrganizationId(id, orgId)
                .orElseThrow(() -> new ResourceNotFoundException("Incident not found"));

        return eventRepository.findByIncidentIdOrderByCreatedAtAsc(id)
                .stream()
                .map(e -> IncidentTimelineDto.builder()
                        .id(e.getId())
                        .eventType(e.getEventType())
                        .description(e.getDescription())
                        .performedBy(e.getPerformedBy())
                        .createdAt(e.getCreatedAt())
                        .build())
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<UserProfileDto> getDevelopers() {
        UUID orgId = securityUtils.getCurrentOrganizationId();
        return userRepository.findByOrganizationId(orgId).stream()
                .map(u -> UserProfileDto.builder()
                        .id(u.getId())
                        .fullName(u.getFullName())
                        .email(u.getEmail())
                        .role(u.getRole().name())
                        .organizationId(orgId)
                        .build())
                .collect(Collectors.toList());
    }

    @Transactional
    public void createAutomaticIncident(MonitoredApi api, String title, String description, IncidentSeverity severity) {
        List<IncidentStatus> activeStatuses = List.of(IncidentStatus.OPEN, IncidentStatus.ACKNOWLEDGED, IncidentStatus.INVESTIGATING);
        Optional<Incident> existing = incidentRepository.findFirstByApiIdAndStatusIn(api.getId(), activeStatuses);
        if (existing.isPresent()) {
            log.debug("Active incident {} already exists for API '{}'. Skipping duplicate creation.", existing.get().getIncidentCode(), api.getName());
            return;
        }

        String code = "INC-" + (1000 + (int)(Math.random() * 9000));

        Incident incident = new Incident();
        incident.setIncidentCode(code);
        incident.setApi(api);
        incident.setTitle(title);
        incident.setDescription(description);
        incident.setSeverity(severity);
        incident.setStatus(IncidentStatus.OPEN);
        incident.setCreatedAt(LocalDateTime.now());

        Incident saved = incidentRepository.save(incident);

        recordEvent(saved, "FAILURE_DETECTED", "Consecutive health check failures threshold breached for API: " + api.getName(), "Monitoring Engine");
        recordEvent(saved, "INCIDENT_CREATED", "Incident created with severity " + severity, "Monitoring Engine");

        notificationService.notifyIncidentCreated(saved);
        webSocketService.broadcastIncidentUpdate(mapToResponse(saved));

        log.info("Automatically generated incident {} for API '{}'", saved.getIncidentCode(), api.getName());
    }

    @Transactional
    public void autoResolveIncident(MonitoredApi api) {
        List<IncidentStatus> activeStatuses = List.of(IncidentStatus.OPEN, IncidentStatus.ACKNOWLEDGED, IncidentStatus.INVESTIGATING);
        Optional<Incident> openIncidentOpt = incidentRepository.findFirstByApiIdAndStatusIn(api.getId(), activeStatuses);

        if (openIncidentOpt.isPresent()) {
            Incident incident = openIncidentOpt.get();
            incident.setStatus(IncidentStatus.RESOLVED);
            incident.setResolvedAt(LocalDateTime.now());
            incident.setResolutionNote("Automated recovery: API passed consecutive health checks and is back UP.");

            Incident saved = incidentRepository.save(incident);

            recordEvent(saved, "API_RECOVERED", "API responded with healthy status and latency within SLA.", "Monitoring Engine");
            recordEvent(saved, "INCIDENT_RESOLVED", "Incident auto-resolved upon verified service recovery.", "Monitoring Engine");

            notificationService.notifyIncidentResolved(saved);
            webSocketService.broadcastIncidentUpdate(mapToResponse(saved));

            log.info("Auto-resolved incident {} for API '{}'", saved.getIncidentCode(), api.getName());
        }
    }

    private void recordEvent(Incident incident, String eventType, String description, String performedBy) {
        IncidentEvent event = new IncidentEvent();
        event.setIncident(incident);
        event.setEventType(eventType);
        event.setDescription(description);
        event.setPerformedBy(performedBy);
        event.setCreatedAt(LocalDateTime.now());
        eventRepository.save(event);
    }

    private IncidentResponse mapToResponse(Incident incident) {
        return IncidentResponse.builder()
                .id(incident.getId())
                .incidentCode(incident.getIncidentCode())
                .apiId(incident.getApi().getId())
                .apiName(incident.getApi().getName())
                .apiEndpoint(incident.getApi().getEndpointUrl())
                .title(incident.getTitle())
                .description(incident.getDescription())
                .severity(incident.getSeverity())
                .status(incident.getStatus())
                .assignedUserId(incident.getAssignedUser() != null ? incident.getAssignedUser().getId() : null)
                .assignedUserName(incident.getAssignedUser() != null ? incident.getAssignedUser().getFullName() : "Unassigned")
                .createdAt(incident.getCreatedAt())
                .acknowledgedAt(incident.getAcknowledgedAt())
                .investigatingAt(incident.getInvestigatingAt())
                .resolvedAt(incident.getResolvedAt())
                .resolutionNote(incident.getResolutionNote())
                .build();
    }
}
