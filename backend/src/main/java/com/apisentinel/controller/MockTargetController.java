package com.apisentinel.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/health")
@Tag(name = "Mock Sample APIs", description = "Test endpoints to verify monitoring engine behaviors (normal, slow, error, timeout, unhealthy)")
public class MockTargetController {

    @GetMapping("/normal")
    @Operation(summary = "Healthy API endpoint (200 OK fast)")
    public ResponseEntity<Map<String, Object>> normal() {
        return ResponseEntity.ok(Map.of(
                "status", "UP",
                "message", "Service operating nominally",
                "timestamp", System.currentTimeMillis()
        ));
    }

    @GetMapping("/slow")
    @Operation(summary = "Degraded slow API endpoint (200 OK after 1500ms delay to test latency threshold breach)")
    public ResponseEntity<Map<String, Object>> slow() {
        try {
            Thread.sleep(1500);
        } catch (InterruptedException ignored) {}

        return ResponseEntity.ok(Map.of(
                "status", "DEGRADED",
                "message", "Service under elevated load",
                "delayMs", 1500
        ));
    }

    @GetMapping("/error")
    @Operation(summary = "Failing API endpoint (500 Internal Server Error)")
    public ResponseEntity<Map<String, Object>> error() {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of(
                "status", "ERROR",
                "error", "Database connection pool exhausted"
        ));
    }

    @GetMapping("/timeout")
    @Operation(summary = "Timing out API endpoint (Sleeps 10s to exceed 5s timeout threshold)")
    public ResponseEntity<Map<String, Object>> timeout() {
        try {
            Thread.sleep(10000);
        } catch (InterruptedException ignored) {}

        return ResponseEntity.ok(Map.of("status", "TIMEOUT_RECOVERED"));
    }

    @GetMapping("/unhealthy")
    @Operation(summary = "Unhealthy service (503 Service Unavailable)")
    public ResponseEntity<Map<String, Object>> unhealthy() {
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(Map.of(
                "status", "DOWN",
                "error", "Service unavailable during scheduled maintenance"
        ));
    }
}
