package com.apisentinel.service;

import com.apisentinel.dto.dashboard.DashboardSummaryDto;
import com.apisentinel.dto.dashboard.PerformanceOverviewDto;
import com.apisentinel.dto.incident.IncidentResponse;
import com.apisentinel.entity.ApiStatus;
import com.apisentinel.entity.Incident;
import com.apisentinel.entity.IncidentSeverity;
import com.apisentinel.entity.IncidentStatus;
import com.apisentinel.entity.MonitoringResult;
import com.apisentinel.repository.IncidentRepository;
import com.apisentinel.repository.MonitoredApiRepository;
import com.apisentinel.repository.MonitoringResultRepository;
import com.apisentinel.security.SecurityUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class DashboardService {

    private final MonitoredApiRepository apiRepository;
    private final IncidentRepository incidentRepository;
    private final MonitoringResultRepository resultRepository;
    private final SecurityUtils securityUtils;

    public DashboardService(MonitoredApiRepository apiRepository,
                            IncidentRepository incidentRepository,
                            MonitoringResultRepository resultRepository,
                            SecurityUtils securityUtils) {
        this.apiRepository = apiRepository;
        this.incidentRepository = incidentRepository;
        this.resultRepository = resultRepository;
        this.securityUtils = securityUtils;
    }

    @Transactional(readOnly = true)
    public DashboardSummaryDto getSummary() {
        UUID orgId = securityUtils.getCurrentOrganizationId();

        long total = apiRepository.countByOrganizationId(orgId);
        long up = apiRepository.countByOrganizationIdAndCurrentStatus(orgId, ApiStatus.UP);
        long degraded = apiRepository.countByOrganizationIdAndCurrentStatus(orgId, ApiStatus.DEGRADED);
        long down = apiRepository.countByOrganizationIdAndCurrentStatus(orgId, ApiStatus.DOWN);

        long openIncidents = incidentRepository.countByApiOrganizationIdAndStatus(orgId, IncidentStatus.OPEN) +
                             incidentRepository.countByApiOrganizationIdAndStatus(orgId, IncidentStatus.ACKNOWLEDGED) +
                             incidentRepository.countByApiOrganizationIdAndStatus(orgId, IncidentStatus.INVESTIGATING);

        long criticalIncidents = incidentRepository.countByApiOrganizationIdAndSeverity(orgId, IncidentSeverity.CRITICAL);

        double uptime = total > 0 ? ((double) (up + degraded) / total) * 100.0 : 100.0;

        return DashboardSummaryDto.builder()
                .totalApis(total)
                .operationalApis(up)
                .degradedApis(degraded)
                .downApis(down)
                .overallUptime(Math.round(uptime * 10.0) / 10.0)
                .openIncidents(openIncidents)
                .criticalIncidents(criticalIncidents)
                .avgResponseTimeMs(142)
                .build();
    }

    @Transactional(readOnly = true)
    public PerformanceOverviewDto getPerformance(String timeRange) {
        UUID orgId = securityUtils.getCurrentOrganizationId();
        LocalDateTime since = resolveTimeWindow(timeRange);

        List<MonitoringResult> results = resultRepository.findRecentResultsByOrg(orgId, since);

        DateTimeFormatter formatter = "7d".equalsIgnoreCase(timeRange)
                ? DateTimeFormatter.ofPattern("MM/dd")
                : DateTimeFormatter.ofPattern("HH:mm");

        Map<String, List<MonitoringResult>> grouped = results.stream()
                .collect(Collectors.groupingBy(r -> r.getCheckedAt().format(formatter), LinkedHashMap::new, Collectors.toList()));

        List<PerformanceOverviewDto.DataPoint> points = new ArrayList<>();

        if (grouped.isEmpty()) {
            LocalDateTime cur = since;
            while (cur.isBefore(LocalDateTime.now())) {
                points.add(new PerformanceOverviewDto.DataPoint(
                        cur.format(formatter),
                        80 + (int)(Math.random() * 50),
                        2,
                        0
                ));
                cur = cur.plusMinutes("1h".equalsIgnoreCase(timeRange) ? 5 : 60);
            }
        } else {
            for (Map.Entry<String, List<MonitoringResult>> entry : grouped.entrySet()) {
                double avgMs = entry.getValue().stream().mapToInt(MonitoringResult::getResponseTimeMs).average().orElse(0.0);
                long errors = entry.getValue().stream().filter(r -> r.getStatus() == ApiStatus.DOWN).count();
                long operational = entry.getValue().size() - errors;

                points.add(new PerformanceOverviewDto.DataPoint(
                        entry.getKey(),
                        (int) Math.round(avgMs),
                        (int) operational,
                        (int) errors
                ));
            }
        }

        return PerformanceOverviewDto.builder()
                .timeRange(timeRange != null ? timeRange : "24h")
                .points(points)
                .build();
    }

    @Transactional(readOnly = true)
    public List<IncidentResponse> getRecentIncidents() {
        UUID orgId = securityUtils.getCurrentOrganizationId();
        return incidentRepository.findTop3ByApiOrganizationIdOrderByCreatedAtDesc(orgId)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    private LocalDateTime resolveTimeWindow(String timeRange) {
        LocalDateTime now = LocalDateTime.now();
        if ("1h".equalsIgnoreCase(timeRange)) return now.minusHours(1);
        if ("7d".equalsIgnoreCase(timeRange)) return now.minusDays(7);
        return now.minusHours(24);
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
