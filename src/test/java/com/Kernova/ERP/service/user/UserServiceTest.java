package com.Kernova.ERP.service.user;

import com.Kernova.ERP.domain.model.Role;
import com.Kernova.ERP.domain.model.User;
import com.Kernova.ERP.domain.repository.RoleRepository;
import com.Kernova.ERP.domain.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private RoleRepository roleRepository;

    private UserService userService;

    @BeforeEach
    void setUp() {
        userService = new UserService(userRepository, passwordEncoder, roleRepository);
    }

    @Test
    void createUser_shouldEncodePassword() {
        User user = new User();
        user.setUsername("firass");
        user.setEmail("firass@test.com");
        user.setPassword("Password123");

        when(userRepository.existsByEmail("firass@test.com")).thenReturn(false);
        when(passwordEncoder.encode("Password123")).thenReturn("$2a$10$hashedPassword");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        User result = userService.createUser(user);

        assertEquals("$2a$10$hashedPassword", result.getPassword());
        assertEquals("ACTIVE", result.getStatus());
        assertNotNull(result.getCreatedAt());
        verify(passwordEncoder).encode("Password123");
        verify(userRepository).save(any(User.class));
    }

    @Test
    void createUser_shouldNotSavePlainTextPassword() {
        User user = new User();
        user.setUsername("firass");
        user.setEmail("firass2@test.com");
        user.setPassword("Password123");

        when(userRepository.existsByEmail("firass2@test.com")).thenReturn(false);
        when(passwordEncoder.encode("Password123")).thenReturn("$2a$10$hashedPassword");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        User result = userService.createUser(user);

        assertNotEquals("Password123", result.getPassword());
    }

    @Test
    void createUser_shouldRejectDuplicateEmail() {
        User user = new User();
        user.setEmail("existing@test.com");
        user.setPassword("Password123");

        when(userRepository.existsByEmail("existing@test.com")).thenReturn(true);

        assertThrows(IllegalArgumentException.class, () -> userService.createUser(user));
        verify(userRepository, never()).save(any());
    }

    @Test
    void createUser_shouldRetrieveRoleIfProvided() {
        User user = new User();
        user.setEmail("user@test.com");
        user.setPassword("Password123");
        Role inputRole = new Role();
        inputRole.setId(2L);
        user.setRole(inputRole);

        Role dbRole = new Role(2L, "EMPLOYEE");

        when(userRepository.existsByEmail("user@test.com")).thenReturn(false);
        when(roleRepository.findById(2L)).thenReturn(Optional.of(dbRole));
        when(passwordEncoder.encode("Password123")).thenReturn("$2a$10$hashedPassword");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        User result = userService.createUser(user);

        assertNotNull(result.getRole());
        assertEquals("EMPLOYEE", result.getRole().getName());
    }

    @Test
    void updateUser_shouldNotModifyPasswordWhenNoPasswordProvided() {
        User existingUser = new User();
        existingUser.setId(1L);
        existingUser.setUsername("oldUser");
        existingUser.setEmail("user@test.com");
        existingUser.setPassword("$2a$10$existingHashedPassword");

        User updateUser = new User();
        updateUser.setUsername("newUser");
        updateUser.setEmail("user@test.com");
        updateUser.setPassword(null);

        when(userRepository.findById(1L)).thenReturn(Optional.of(existingUser));
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        User result = userService.updateUser(1L, updateUser);

        assertEquals("newUser", result.getUsername());
        assertEquals("$2a$10$existingHashedPassword", result.getPassword());
        verify(passwordEncoder, never()).encode(any());
    }

    @Test
    void updateUser_shouldEncodeNewPasswordWhenProvided() {
        User existingUser = new User();
        existingUser.setId(1L);
        existingUser.setUsername("oldUser");
        existingUser.setEmail("user@test.com");
        existingUser.setPassword("$2a$10$existingHashedPassword");

        User updateUser = new User();
        updateUser.setPassword("newPassword123");

        when(userRepository.findById(1L)).thenReturn(Optional.of(existingUser));
        when(passwordEncoder.encode("newPassword123")).thenReturn("$2a$10$newHashedPassword");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        User result = userService.updateUser(1L, updateUser);

        assertEquals("$2a$10$newHashedPassword", result.getPassword());
        verify(passwordEncoder).encode("newPassword123");
    }
}