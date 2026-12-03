package com.apisentinel;

import com.apisentinel.security.JwtUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class SecurityAndAuthTest {

    private JwtUtils jwtUtils;

    @BeforeEach
    void setUp() {
        jwtUtils = new JwtUtils();
        // Set standard 256-bit test secret and 1-hour expiration
        ReflectionTestUtils.setField(jwtUtils, "jwtSecret", "404E635266556A586E3272357538782F413F4428472B4B6250645367566B5970");
        ReflectionTestUtils.setField(jwtUtils, "jwtExpirationMs", 3600000L);
    }

    @Test
    @DisplayName("Scenario 13a: Valid JWT token is generated and verified with correct claims")
    void testValidJwtToken() {
        String email = "engineer@apisentinel.com";
        UUID userId = UUID.randomUUID();
        UUID orgId = UUID.randomUUID();

        String token = jwtUtils.generateToken(email, userId, "DEVELOPER", orgId);
        assertNotNull(token);
        assertTrue(jwtUtils.validateToken(token));
        assertEquals(email, jwtUtils.getEmailFromToken(token));
    }

    @Test
    @DisplayName("Scenario 13b: Invalid/Tampered JWT authentication token is rejected")
    void testInvalidTamperedJwtToken() {
        String invalidToken = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.invalidPayload.tamperedSignature";
        assertFalse(jwtUtils.validateToken(invalidToken));
    }

    @Test
    @DisplayName("Scenario 13c: Null or empty token is rejected")
    void testNullOrEmptyTokenRejected() {
        assertFalse(jwtUtils.validateToken(""));
        assertFalse(jwtUtils.validateToken(null));
    }
}
