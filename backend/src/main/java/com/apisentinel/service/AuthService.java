package com.apisentinel.service;

import com.apisentinel.dto.auth.AuthResponse;
import com.apisentinel.dto.auth.LoginRequest;
import com.apisentinel.dto.auth.RegisterRequest;
import com.apisentinel.dto.auth.UserProfileDto;
import com.apisentinel.entity.Organization;
import com.apisentinel.entity.Role;
import com.apisentinel.entity.User;
import com.apisentinel.entity.UserNotificationPreference;
import com.apisentinel.exception.BadRequestException;
import com.apisentinel.repository.OrganizationRepository;
import com.apisentinel.repository.UserNotificationPreferenceRepository;
import com.apisentinel.repository.UserRepository;
import com.apisentinel.security.JwtUtils;
import com.apisentinel.security.SecurityUtils;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final OrganizationRepository organizationRepository;
    private final UserNotificationPreferenceRepository preferenceRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtUtils jwtUtils;
    private final SecurityUtils securityUtils;

    public AuthService(UserRepository userRepository,
                       OrganizationRepository organizationRepository,
                       UserNotificationPreferenceRepository preferenceRepository,
                       PasswordEncoder passwordEncoder,
                       AuthenticationManager authenticationManager,
                       JwtUtils jwtUtils,
                       SecurityUtils securityUtils) {
        this.userRepository = userRepository;
        this.organizationRepository = organizationRepository;
        this.preferenceRepository = preferenceRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtUtils = jwtUtils;
        this.securityUtils = securityUtils;
    }

    @Transactional
    public AuthResponse login(LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
        );

        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new BadRequestException("User not found"));

        String token = jwtUtils.generateToken(
                user.getEmail(),
                user.getId(),
                user.getRole().name(),
                user.getOrganization() != null ? user.getOrganization().getId() : null
        );

        return AuthResponse.builder()
                .token(token)
                .type("Bearer")
                .id(user.getId())
                .email(user.getEmail())
                .fullName(user.getFullName())
                .role(user.getRole().name())
                .organizationId(user.getOrganization() != null ? user.getOrganization().getId() : null)
                .organizationName(user.getOrganization() != null ? user.getOrganization().getOrganizationName() : "Personal")
                .build();
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (!request.getPassword().equals(request.getConfirmPassword())) {
            throw new BadRequestException("Password and Confirm Password do not match");
        }

        if (userRepository.existsByEmail(request.getEmail())) {
            throw new BadRequestException("Email is already registered: " + request.getEmail());
        }

        String orgName = request.getOrganizationName();
        if (orgName == null || orgName.isBlank()) {
            orgName = request.getFullName() + "'s Team";
        }
        final String effectiveOrgName = orgName;

        Organization org = organizationRepository.findByOrganizationName(effectiveOrgName)
                .orElseGet(() -> {
                    Organization newOrg = new Organization();
                    newOrg.setOrganizationName(effectiveOrgName);
                    return organizationRepository.save(newOrg);
                });

        User user = new User();
        user.setFullName(request.getFullName());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole(Role.DEVELOPER);
        user.setOrganization(org);

        User savedUser = userRepository.save(user);

        UserNotificationPreference pref = new UserNotificationPreference();
        pref.setUser(savedUser);
        pref.setEmailEnabled(true);
        pref.setIncidentAlerts(true);
        pref.setRecoveryAlerts(true);
        preferenceRepository.save(pref);

        String token = jwtUtils.generateToken(
                savedUser.getEmail(),
                savedUser.getId(),
                savedUser.getRole().name(),
                org.getId()
        );

        return AuthResponse.builder()
                .token(token)
                .type("Bearer")
                .id(savedUser.getId())
                .email(savedUser.getEmail())
                .fullName(savedUser.getFullName())
                .role(savedUser.getRole().name())
                .organizationId(org.getId())
                .organizationName(org.getOrganizationName())
                .build();
    }

    @Transactional(readOnly = true)
    public UserProfileDto getMe() {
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
}
