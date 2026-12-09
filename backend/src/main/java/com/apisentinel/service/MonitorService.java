package com.apisentinel.service;

import com.apisentinel.dto.monitor.*;
import com.apisentinel.entity.*;
import com.apisentinel.exception.BadRequestException;
import com.apisentinel.exception.ResourceNotFoundException;
import com.apisentinel.repository.AiAnalysisRepository;
import com.apisentinel.repository.IncidentCommentRepository;
import com.apisentinel.repository.IncidentEventRepository;
import com.apisentinel.repository.IncidentRepository;
import com.apisentinel.repository.MonitoredApiRepository;
import com.apisentinel.repository.MonitoringResultRepository;
import com.apisentinel.security.SecurityUtils;
import com.apisentinel.websocket.WebSocketService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class MonitorService {

    private static final Logger log = LoggerFactory.getLogger(MonitorService.class);

    private final MonitoredApiRepository apiRepository;
    private final MonitoringResultRepository resultRepository;
    private final IncidentRepository incidentRepository;
    private final IncidentCommentRepository commentRepository;
    private final IncidentEventRepository eventRepository;
    private final AiAnalysisRepository aiAnalysisRepository;
    private final MonitoringEngineService engineService;
    private final SecurityUtils securityUtils;
    private final WebSocketService webSocketService;

    public MonitorService(MonitoredApiRepository apiRepository,
                          MonitoringResultRepository resultRepository,
                          IncidentRepository incidentRepository,
                          IncidentCommentRepository commentRepository,
                          IncidentEventRepository eventRepository,
                          AiAnalysisRepository aiAnalysisRepository,
                          MonitoringEngineService engineService,
                          SecurityUtils securityUtils,
                          WebSocketService webSocketService) {
        this.apiRepository = apiRepository;
        this.resultRepository = resultRepository;
        this.incidentRepository = incidentRepository;
        this.commentRepository = commentRepository;
        this.eventRepository = eventRepository;
        this.aiAnalysisRepository = aiAnalysisRepository;
        this.engineService = engineService;
        this.securityUtils = securityUtils;
        this.webSocketService = webSocketService;
    }

    @Transactional(readOnly = true)
    public List<MonitorResponse> getMonitors(ApiStatus statusFilter) {
        UUID orgId = securityUtils.getCurrentOrganizationId();
        List<MonitoredApi> apis;
        if (statusFilter != null) {
            apis = apiRepository.findByOrganizationIdAndCurrentStatus(orgId, statusFilter);
        } else {
            apis = apiRepository.findByOrganizationId(orgId);
        }
        return apis.stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public MonitorResponse getMonitorById(UUID id) {
        UUID orgId = securityUtils.getCurrentOrganizationId();
        MonitoredApi api = apiRepository.findByIdAndOrganizationId(id, orgId)
                .orElseThrow(() -> new ResourceNotFoundException("Monitor not found with ID: " + id));
        return mapToResponse(api);
    }

    @Transactional
    public MonitorResponse createMonitor(CreateMonitorRequest request) {
        User currentUser = securityUtils.getCurrentUser();
        Organization org = currentUser.getOrganization();

        MonitoredApi api = new MonitoredApi();
        api.setName(request.getName());
        api.setEndpointUrl(request.getEndpointUrl());
        api.setHttpMethod(request.getHttpMethod());
        api.setExpectedStatus(request.getExpectedStatus() != null ? request.getExpectedStatus() : 200);
        api.setIntervalSeconds(request.getIntervalSeconds() != null ? request.getIntervalSeconds() : 60);
        api.setTimeoutSeconds(request.getTimeoutSeconds() != null ? request.getTimeoutSeconds() : 5);
        api.setLatencyThreshold(request.getLatencyThreshold() != null ? request.getLatencyThreshold() : 1000);
        api.setExpectedKeyword(request.getExpectedKeyword());
        api.setHeaders(request.getHeaders());
        api.setRequestBody(request.getRequestBody());
        api.setAuthenticationType(request.getAuthenticationType() != null ? request.getAuthenticationType() : AuthType.NONE);
        api.setEncryptedCredentials(request.getCredentials());
        api.setCurrentStatus(ApiStatus.UP);
        api.setConsecutiveFailures(0);
        api.setIsActive(true);
        api.setOrganization(org);
        api.setCreatedBy(currentUser);
        api.setCreatedAt(LocalDateTime.now());

        MonitoredApi saved = apiRepository.save(api);

        try {
            engineService.executeProbe(saved);
        } catch (Exception e) {
            log.warn("Initial check on new monitor failed: {}", e.getMessage());
        }

        webSocketService.broadcastMonitorUpdate(mapToResponse(saved));
        return mapToResponse(saved);
    }

    @Transactional
    public MonitorResponse updateMonitor(UUID id, UpdateMonitorRequest request) {
        UUID orgId = securityUtils.getCurrentOrganizationId();
        MonitoredApi api = apiRepository.findByIdAndOrganizationId(id, orgId)
                .orElseThrow(() -> new ResourceNotFoundException("Monitor not found with ID: " + id));

        api.setName(request.getName());
        api.setEndpointUrl(request.getEndpointUrl());
        api.setHttpMethod(request.getHttpMethod());
        api.setExpectedStatus(request.getExpectedStatus());
        api.setIntervalSeconds(request.getIntervalSeconds());
        api.setTimeoutSeconds(request.getTimeoutSeconds());
        api.setLatencyThreshold(request.getLatencyThreshold());
        api.setExpectedKeyword(request.getExpectedKeyword());
        api.setHeaders(request.getHeaders());
        api.setRequestBody(request.getRequestBody());
        if (request.getAuthenticationType() != null) {
            api.setAuthenticationType(request.getAuthenticationType());
        }
        if (request.getCredentials() != null && !request.getCredentials().isBlank()) {
            api.setEncryptedCredentials(request.getCredentials());
        }

        MonitoredApi saved = apiRepository.save(api);
        webSocketService.broadcastMonitorUpdate(mapToResponse(saved));
        return mapToResponse(saved);
    }

    @Transactional
    public void deleteMonitor(UUID id) {
        UUID orgId = securityUtils.getCurrentOrganizationId();
        MonitoredApi api = apiRepository.findByIdAndOrganizationId(id, orgId)
                .orElseThrow(() -> new ResourceNotFoundException("Monitor not found with ID: " + id));

        // Delete child records in foreign-key order before deleting the monitor
        List<Incident> incidents = incidentRepository.findByApiIdOrderByCreatedAtDesc(id);
        for (Incident incident : incidents) {
            aiAnalysisRepository.deleteByIncidentId(incident.getId());
            commentRepository.deleteByIncidentId(incident.getId());
            eventRepository.deleteByIncidentId(incident.getId());
        }
        if (!incidents.isEmpty()) {
            incidentRepository.deleteAll(incidents);
        }

        resultRepository.deleteByApiId(id);
        apiRepository.delete(api);
    }

    @Transactional
    public MonitorResponse pauseMonitor(UUID id) {
        UUID orgId = securityUtils.getCurrentOrganizationId();
        MonitoredApi api = apiRepository.findByIdAndOrganizationId(id, orgId)
                .orElseThrow(() -> new ResourceNotFoundException("Monitor not found with ID: " + id));

        api.setIsActive(false);
        api.setCurrentStatus(ApiStatus.PAUSED);
        MonitoredApi saved = apiRepository.save(api);
        webSocketService.broadcastMonitorUpdate(mapToResponse(saved));
        return mapToResponse(saved);
    }

    @Transactional
    public MonitorResponse resumeMonitor(UUID id) {
        UUID orgId = securityUtils.getCurrentOrganizationId();
        MonitoredApi api = apiRepository.findByIdAndOrganizationId(id, orgId)
                .orElseThrow(() -> new ResourceNotFoundException("Monitor not found with ID: " + id));

        api.setIsActive(true);
        api.setCurrentStatus(ApiStatus.UP);
        MonitoredApi saved = apiRepository.save(api);

        engineService.executeProbe(saved);
        webSocketService.broadcastMonitorUpdate(mapToResponse(saved));
        return mapToResponse(saved);
    }

    public TestMonitorResponse testMonitor(UUID id) {
        UUID orgId = securityUtils.getCurrentOrganizationId();
        MonitoredApi api = apiRepository.findByIdAndOrganizationId(id, orgId)
                .orElseThrow(() -> new ResourceNotFoundException("Monitor not found with ID: " + id));

        return engineService.runHttpCheck(
                api.getEndpointUrl(),
                api.getHttpMethod(),
                api.getExpectedStatus(),
                api.getTimeoutSeconds(),
                api.getLatencyThreshold(),
                api.getExpectedKeyword(),
                api.getHeaders(),
                api.getRequestBody(),
                api.getAuthenticationType(),
                api.getEncryptedCredentials()
        );
    }

    @Transactional(readOnly = true)
    public Page<MonitoringHistoryItemDto> getHistory(UUID id, Pageable pageable) {
        UUID orgId = securityUtils.getCurrentOrganizationId();
        apiRepository.findByIdAndOrganizationId(id, orgId)
                .orElseThrow(() -> new ResourceNotFoundException("Monitor not found with ID: " + id));

        return resultRepository.findByApiIdOrderByCheckedAtDesc(id, pageable)
                .map(r -> MonitoringHistoryItemDto.builder()
                        .id(r.getId())
                        .checkedAt(r.getCheckedAt())
                        .httpStatusCode(r.getHttpStatusCode())
                        .status(r.getStatus())
                        .responseTimeMs(r.getResponseTimeMs())
                        .errorMessage(r.getErrorMessage())
                        .validationPassed(r.getValidationPassed())
                        .build());
    }

    @Transactional(readOnly = true)
    public MonitorAnalyticsDto getAnalytics(UUID id, String timeRange) {
        UUID orgId = securityUtils.getCurrentOrganizationId();
        MonitoredApi api = apiRepository.findByIdAndOrganizationId(id, orgId)
                .orElseThrow(() -> new ResourceNotFoundException("Monitor not found with ID: " + id));

        LocalDateTime since = resolveTimeWindow(timeRange);
        List<MonitoringResult> results = resultRepository.findByApiIdAndCheckedAtAfterOrderByCheckedAtAsc(id, since);

        long total = results.size();
        long failed = results.stream().filter(r -> r.getStatus() == ApiStatus.DOWN).count();
        double uptime = total > 0 ? ((double) (total - failed) / total) * 100.0 : 100.0;
        double errorRate = total > 0 ? ((double) failed / total) * 100.0 : 0.0;

        double avgLatency = results.stream().mapToInt(MonitoringResult::getResponseTimeMs).average().orElse(0.0);
        int minLatency = results.stream().mapToInt(MonitoringResult::getResponseTimeMs).min().orElse(0);
        int maxLatency = results.stream().mapToInt(MonitoringResult::getResponseTimeMs).max().orElse(0);

        int p95 = 0;
        if (!results.isEmpty()) {
            List<Integer> sorted = results.stream().map(MonitoringResult::getResponseTimeMs).sorted().collect(Collectors.toList());
            int p95Index = (int) Math.ceil(0.95 * sorted.size()) - 1;
            p95 = sorted.get(Math.max(0, Math.min(p95Index, sorted.size() - 1)));
        }

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm");
        List<MonitorAnalyticsDto.HistoryPointDto> points = results.stream()
                .map(r -> new MonitorAnalyticsDto.HistoryPointDto(
                        r.getCheckedAt().format(formatter),
                        r.getResponseTimeMs(),
                        r.getStatus().name(),
                        r.getHttpStatusCode()
                ))
                .collect(Collectors.toList());

        return MonitorAnalyticsDto.builder()
                .uptimePercentage(Math.round(uptime * 100.0) / 100.0)
                .averageResponseTime(Math.round(avgLatency * 10.0) / 10.0)
                .minResponseTime(minLatency)
                .maxResponseTime(maxLatency)
                .totalChecks(total)
                .failedChecks(failed)
                .errorRate(Math.round(errorRate * 100.0) / 100.0)
                .downtimeMinutes((long) (failed * (api.getIntervalSeconds() / 60.0)))
                .p95ResponseTime(p95)
                .mttdSeconds(api.getIntervalSeconds() * 3L)
                .mttrSeconds(600L)
                .historyPoints(points)
                .build();
    }

    @Transactional(readOnly = true)
    public List<com.apisentinel.dto.incident.IncidentResponse> getIncidentsForMonitor(UUID apiId) {
        UUID orgId = securityUtils.getCurrentOrganizationId();
        MonitoredApi api = apiRepository.findByIdAndOrganizationId(apiId, orgId)
                .orElseThrow(() -> new ResourceNotFoundException("Monitor not found"));
        return incidentRepository.findByApiIdOrderByCreatedAtDesc(api.getId()).stream()
                .map(i -> com.apisentinel.dto.incident.IncidentResponse.builder()
                        .id(i.getId())
                        .incidentCode(i.getIncidentCode())
                        .apiId(api.getId())
                        .apiName(api.getName())
                        .title(i.getTitle())
                        .severity(i.getSeverity())
                        .status(i.getStatus())
                        .assignedUserName(i.getAssignedUser() != null ? i.getAssignedUser().getFullName() : "Unassigned")
                        .createdAt(i.getCreatedAt())
                        .resolvedAt(i.getResolvedAt())
                        .build())
                .collect(Collectors.toList());
    }

    private LocalDateTime resolveTimeWindow(String timeRange) {
        LocalDateTime now = LocalDateTime.now();
        if ("1h".equalsIgnoreCase(timeRange)) return now.minusHours(1);
        if ("7d".equalsIgnoreCase(timeRange)) return now.minusDays(7);
        if ("30d".equalsIgnoreCase(timeRange)) return now.minusDays(30);
        return now.minusHours(24);
    }

    private MonitorResponse mapToResponse(MonitoredApi api) {
        return MonitorResponse.builder()
                .id(api.getId())
                .name(api.getName())
                .endpointUrl(api.getEndpointUrl())
                .httpMethod(api.getHttpMethod())
                .expectedStatus(api.getExpectedStatus())
                .intervalSeconds(api.getIntervalSeconds())
                .timeoutSeconds(api.getTimeoutSeconds())
                .latencyThreshold(api.getLatencyThreshold())
                .expectedKeyword(api.getExpectedKeyword())
                .headers(api.getHeaders())
                .requestBody(api.getRequestBody())
                .authenticationType(api.getAuthenticationType())
                .currentStatus(api.getCurrentStatus())
                .consecutiveFailures(api.getConsecutiveFailures())
                .isActive(api.getIsActive())
                .lastResponseTimeMs(api.getLastResponseTimeMs())
                .lastChecked(api.getLastChecked())
                .createdAt(api.getCreatedAt())
                .build();
    }
}
