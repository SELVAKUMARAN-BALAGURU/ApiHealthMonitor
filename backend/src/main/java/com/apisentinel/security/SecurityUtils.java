package com.apisentinel.security;

import com.apisentinel.entity.User;
import com.apisentinel.exception.UnauthorizedException;
import com.apisentinel.repository.UserRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class SecurityUtils {

    private final UserRepository userRepository;

    public SecurityUtils(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated() || !(authentication.getPrincipal() instanceof UserDetailsImpl userDetails)) {
            throw new UnauthorizedException("User is not authenticated");
        }

        return userRepository.findById(userDetails.getId())
                .orElseThrow(() -> new UnauthorizedException("Authenticated user not found in database"));
    }

    public UUID getCurrentOrganizationId() {
        User user = getCurrentUser();
        if (user.getOrganization() == null) {
            throw new UnauthorizedException("User does not belong to any organization");
        }
        return user.getOrganization().getId();
    }
}
