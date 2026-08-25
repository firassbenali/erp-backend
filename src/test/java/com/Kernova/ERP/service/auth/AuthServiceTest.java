package com.Kernova.ERP.service.auth;

import com.Kernova.ERP.domain.model.Role;
import com.Kernova.ERP.domain.model.User;
import com.Kernova.ERP.domain.repository.RoleRepository;
import com.Kernova.ERP.domain.repository.UserRepository;
import com.Kernova.ERP.service.security.JwtService;
import com.Kernova.ERP.web.dto.request.LoginRequest;
import com.Kernova.ERP.web.dto.response.AuthResponse;
import com.Kernova.ERP.web.mapper.UserMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private RoleRepository roleRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtService jwtService;

    private UserMapper userMapper;
    private AuthService authService;

    @BeforeEach
    void setUp() {
        userMapper = new UserMapper();
        authService = new AuthService(userRepository, roleRepository, passwordEncoder, jwtService, userMapper);
    }

    @Test
    void login_shouldSucceedWithCorrectCredentialsAndGenerateJwt() {
        User user = new User();
        user.setId(1L);
        user.setUsername("john");
        user.setEmail("john@example.com");
        user.setPassword("$2a$10$encodedPassword");
        user.setStatus("ACTIVE");
        user.setRole(new Role(1L, "ADMIN"));

        LoginRequest request = new LoginRequest("john@example.com", "password123");

        when(userRepository.findByEmail("john@example.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("password123", "$2a$10$encodedPassword")).thenReturn(true);
        when(jwtService.generateToken(user)).thenReturn("mocked.jwt.token");
        when(jwtService.getJwtExpiration()).thenReturn(3600L);

        AuthResponse response = authService.login(request);

        assertNotNull(response);
        assertEquals("mocked.jwt.token", response.getAccessToken());
        assertEquals("Bearer", response.getTokenType());
        assertEquals(3600L, response.getExpiresIn());
        assertNotNull(response.getUser());
        assertEquals("john@example.com", response.getUser().getEmail());
        assertEquals("ADMIN", response.getUser().getRole());

        verify(jwtService).generateToken(user);
    }

    @Test
    void login_shouldFailWithIncorrectPassword() {
        User user = new User();
        user.setEmail("john@example.com");
        user.setPassword("$2a$10$encodedPassword");

        LoginRequest request = new LoginRequest("john@example.com", "wrongPassword");

        when(userRepository.findByEmail("john@example.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("wrongPassword", "$2a$10$encodedPassword")).thenReturn(false);

        assertThrows(BadCredentialsException.class, () -> authService.login(request));
        verify(jwtService, never()).generateToken(any());
    }

    @Test
    void login_shouldFailIfUserDoesNotExist() {
        LoginRequest request = new LoginRequest("nonexistent@example.com", "password123");

        when(userRepository.findByEmail("nonexistent@example.com")).thenReturn(Optional.empty());

        assertThrows(BadCredentialsException.class, () -> authService.login(request));
        verify(jwtService, never()).generateToken(any());
    }

    @Test
    void login_shouldFailIfUserIsInactive() {
        User user = new User();
        user.setEmail("john@example.com");
        user.setPassword("$2a$10$encodedPassword");
        user.setStatus("INACTIVE");

        LoginRequest request = new LoginRequest("john@example.com", "password123");

        when(userRepository.findByEmail("john@example.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("password123", "$2a$10$encodedPassword")).thenReturn(true);

        assertThrows(BadCredentialsException.class, () -> authService.login(request));
        verify(jwtService, never()).generateToken(any());
    }
}
