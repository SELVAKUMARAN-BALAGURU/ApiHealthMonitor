package com.apisentinel.controller;

import com.apisentinel.dto.auth.UserProfileDto;
import com.apisentinel.dto.settings.ChangePasswordRequest;
import com.apisentinel.dto.settings.MonitoringPreferencesDto;
import com.apisentinel.dto.settings.UpdateProfileRequest;
import com.apisentinel.service.SettingsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/settings")
@Tag(name = "Settings", description = "User profile, password change, and monitoring defaults")
public class SettingsController {

    private final SettingsService settingsService;

    public SettingsController(SettingsService settingsService) {
        this.settingsService = settingsService;
    }

    @GetMapping("/profile")
    @Operation(summary = "Get user profile details")
    public ResponseEntity<UserProfileDto> getProfile() {
        return ResponseEntity.ok(settingsService.getProfile());
    }

    @PutMapping("/profile")
    @Operation(summary = "Update user name or email")
    public ResponseEntity<UserProfileDto> updateProfile(@Valid @RequestBody UpdateProfileRequest request) {
        return ResponseEntity.ok(settingsService.updateProfile(request));
    }

    @PutMapping("/password")
    @Operation(summary = "Change user password")
    public ResponseEntity<Void> changePassword(@Valid @RequestBody ChangePasswordRequest request) {
        settingsService.changePassword(request);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/preferences")
    @Operation(summary = "Get default monitoring intervals and thresholds")
    public ResponseEntity<MonitoringPreferencesDto> getMonitoringPreferences() {
        return ResponseEntity.ok(settingsService.getMonitoringPreferences());
    }

    @PutMapping("/preferences")
    @Operation(summary = "Update default monitoring intervals and thresholds")
    public ResponseEntity<MonitoringPreferencesDto> updateMonitoringPreferences(@RequestBody MonitoringPreferencesDto dto) {
        return ResponseEntity.ok(settingsService.updateMonitoringPreferences(dto));
    }
}
