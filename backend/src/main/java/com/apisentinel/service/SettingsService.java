package com.apisentinel.service;

import com.apisentinel.dto.auth.UserProfileDto;
import com.apisentinel.dto.settings.ChangePasswordRequest;
import com.apisentinel.dto.settings.MonitoringPreferencesDto;
import com.apisentinel.dto.settings.UpdateProfileRequest;
import com.apisentinel.entity.User;
import com.apisentinel.exception.BadRequestException;
import com.apisentinel.repository.UserRepository;
import com.apisentinel.security.SecurityUtils;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SettingsService {

    private final UserRepository userRepository;
    private final SecurityUtils securityUtils;
    private final PasswordEncoder passwordEncoder;

    public SettingsService(UserRepository userRepository,
                           SecurityUtils securityUtils,
                           PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.securityUtils = securityUtils;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional(readOnly = true)
    public UserProfileDto getProfile() {
        User user = securityUtils.getCurrentUser();
        return UserProfileDto.builder()
                .id(user.getId())
                .fullName(user.getFullName())
                .email(user.getEmail())
                .role(user.getRole().name())
                .organizationId(user.getOrganization() != null ? user.getOrganization().getId() : null)
                .organizationName(user.getOrganization() != null ? user.getOrganization().getOrganizationName() : "Personal")
                .build();
    }

    @Transactional
    public UserProfileDto updateProfile(UpdateProfileRequest request) {
        User user = securityUtils.getCurrentUser();

        if (!user.getEmail().equalsIgnoreCase(request.getEmail()) && userRepository.existsByEmail(request.getEmail())) {
            throw new BadRequestException("Email is already in use by another account");
        }

        user.setFullName(request.getFullName());
        user.setEmail(request.getEmail());
        User saved = userRepository.save(user);

        return UserProfileDto.builder()
                .id(saved.getId())
                .fullName(saved.getFullName())
                .email(saved.getEmail())
                .role(saved.getRole().name())
                .organizationId(saved.getOrganization() != null ? saved.getOrganization().getId() : null)
                .organizationName(saved.getOrganization() != null ? saved.getOrganization().getOrganizationName() : "Personal")
                .build();
    }

    @Transactional
    public void changePassword(ChangePasswordRequest request) {
        User user = securityUtils.getCurrentUser();

        if (!passwordEncoder.matches(request.getCurrentPassword(), user.getPassword())) {
            throw new BadRequestException("Current password is incorrect");
        }

        if (!request.getNewPassword().equals(request.getConfirmPassword())) {
            throw new BadRequestException("New password and confirm password do not match");
        }

        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);
    }

    public MonitoringPreferencesDto getMonitoringPreferences() {
        return MonitoringPreferencesDto.builder()
                .defaultIntervalSeconds(60)
                .defaultTimeoutSeconds(5)
                .defaultLatencyThreshold(1000)
                .build();
    }

    public MonitoringPreferencesDto updateMonitoringPreferences(MonitoringPreferencesDto dto) {
        return dto;
    }
}
