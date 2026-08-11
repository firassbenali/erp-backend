package com.Kernova.ERP.service.security;

import com.Kernova.ERP.domain.model.Role;
import com.Kernova.ERP.domain.model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class JwtServiceTest {

    private JwtService jwtService;
    private final String secret = "404E635266556A586E3272357538782F413F4428472B4B6250645367566B5970";
    private final long expiration = 3600000; // 1 hour

    @BeforeEach
    void setUp() {
        jwtService = new JwtService(secret, expiration);
    }

    @Test
    void generateToken_shouldCreateValidTokenWithSubjectAndRole() {
        User user = new User();
        user.setId(1L);
        user.setEmail("user@example.com");
        user.setRole(new Role(1L, "ADMIN"));

        String token = jwtService.generateToken(user);

        assertNotNull(token);
        assertFalse(token.isBlank());
        assertEquals("user@example.com", jwtService.extractEmail(token));
        assertTrue(jwtService.isTokenValid(token, "user@example.com"));
    }

    @Test
    void isTokenValid_shouldReturnFalseForDifferentEmail() {
        User user = new User();
        user.setId(1L);
        user.setEmail("user@example.com");

        String token = jwtService.generateToken(user);

        assertFalse(jwtService.isTokenValid(token, "other@example.com"));
    }

    @Test
    void isTokenValid_shouldReturnFalseForExpiredToken() {
        JwtService expiredJwtService = new JwtService(secret, -1000); // already expired
        User user = new User();
        user.setId(1L);
        user.setEmail("user@example.com");

        String token = expiredJwtService.generateToken(user);

        assertFalse(expiredJwtService.isTokenValid(token, "user@example.com"));
    }
}
