package com.apisentinel.controller;

import com.apisentinel.dto.incident.IncidentResponse;
import com.apisentinel.dto.monitor.*;
import com.apisentinel.entity.ApiStatus;
import com.apisentinel.service.MonitorService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/monitors")
@Tag(name = "API Monitors", description = "Endpoints for managing and analyzing registered API monitors")
public class MonitorController {

    private final MonitorService monitorService;

    public MonitorController(MonitorService monitorService) {
        this.monitorService = monitorService;
    }

    @GetMapping
    @Operation(summary = "List all registered API monitors for the organization")
    public ResponseEntity<List<MonitorResponse>> getMonitors(@RequestParam(required = false) ApiStatus status) {
        return ResponseEntity.ok(monitorService.getMonitors(status));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get detailed information for a specific API monitor")
    public ResponseEntity<MonitorResponse> getMonitorById(@PathVariable UUID id) {
        return ResponseEntity.ok(monitorService.getMonitorById(id));
    }

    @PostMapping
    @Operation(summary = "Register a new API monitor")
    public ResponseEntity<MonitorResponse> createMonitor(@Valid @RequestBody CreateMonitorRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(monitorService.createMonitor(request));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update an existing API monitor configuration")
    public ResponseEntity<MonitorResponse> updateMonitor(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateMonitorRequest request
    ) {
        return ResponseEntity.ok(monitorService.updateMonitor(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete an API monitor (Requires ADMIN role)")
    public ResponseEntity<Void> deleteMonitor(@PathVariable UUID id) {
        monitorService.deleteMonitor(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/pause")
    @Operation(summary = "Pause automated health checks for a monitor")
    public ResponseEntity<MonitorResponse> pauseMonitor(@PathVariable UUID id) {
        return ResponseEntity.ok(monitorService.pauseMonitor(id));
    }

    @PatchMapping("/{id}/resume")
    @Operation(summary = "Resume automated health checks for a monitor")
    public ResponseEntity<MonitorResponse> resumeMonitor(@PathVariable UUID id) {
        return ResponseEntity.ok(monitorService.resumeMonitor(id));
    }

    @PostMapping("/{id}/test")
    @Operation(summary = "Trigger a manual on-demand health check for an existing monitor")
    public ResponseEntity<TestMonitorResponse> testMonitor(@PathVariable UUID id) {
        return ResponseEntity.ok(monitorService.testMonitor(id));
    }

    @GetMapping("/{id}/history")
    @Operation(summary = "Get paginated health check logs for an API monitor")
    public ResponseEntity<Page<MonitoringHistoryItemDto>> getHistory(
            @PathVariable UUID id,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "15") int size
    ) {
        PageRequest pageRequest = PageRequest.of(page, size, Sort.by("checkedAt").descending());
        return ResponseEntity.ok(monitorService.getHistory(id, pageRequest));
    }

    @GetMapping("/{id}/analytics")
    @Operation(summary = "Get aggregated uptime and latency analytics for an API monitor")
    public ResponseEntity<MonitorAnalyticsDto> getAnalytics(
            @PathVariable UUID id,
            @RequestParam(defaultValue = "24h") String timeRange
    ) {
        return ResponseEntity.ok(monitorService.getAnalytics(id, timeRange));
    }

    @GetMapping("/{id}/incidents")
    @Operation(summary = "Get incidents associated with this API monitor")
    public ResponseEntity<List<IncidentResponse>> getIncidentsForMonitor(@PathVariable UUID id) {
        return ResponseEntity.ok(monitorService.getIncidentsForMonitor(id));
    }
}
