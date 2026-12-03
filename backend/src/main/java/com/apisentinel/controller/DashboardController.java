package com.apisentinel.controller;

import com.apisentinel.dto.dashboard.DashboardSummaryDto;
import com.apisentinel.dto.dashboard.PerformanceOverviewDto;
import com.apisentinel.dto.incident.IncidentResponse;
import com.apisentinel.service.DashboardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/dashboard")
@Tag(name = "Dashboard", description = "High-level overview metrics, status counts, and performance charts")
public class DashboardController {

    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping("/summary")
    @Operation(summary = "Get high-level summary cards (Total, Up, Degraded, Down, Uptime, Incidents)")
    public ResponseEntity<DashboardSummaryDto> getSummary() {
        return ResponseEntity.ok(dashboardService.getSummary());
    }

    @GetMapping("/performance")
    @Operation(summary = "Get response-time performance trend data points for chart display")
    public ResponseEntity<PerformanceOverviewDto> getPerformance(@RequestParam(defaultValue = "24h") String timeRange) {
        return ResponseEntity.ok(dashboardService.getPerformance(timeRange));
    }

    @GetMapping("/recent-incidents")
    @Operation(summary = "Get the latest 3 incidents for the dashboard feed")
    public ResponseEntity<List<IncidentResponse>> getRecentIncidents() {
        return ResponseEntity.ok(dashboardService.getRecentIncidents());
    }
}
