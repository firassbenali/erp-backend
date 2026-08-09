package com.Kernova.ERP.service.user;

import com.Kernova.ERP.domain.model.User;
import com.Kernova.ERP.domain.repository.RoleRepository;
import com.Kernova.ERP.domain.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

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

    @Test
    void createUser_shouldEncodePassword() {

        // Arrange
        userService = new UserService(
                userRepository,
                passwordEncoder,
                roleRepository
        );

        User user = new User();
        user.setUsername("firass");
        user.setEmail("firass@test.com");
        user.setPassword("Password123");

        when(userRepository.existsByEmail("firass@test.com"))
                .thenReturn(false);

        when(passwordEncoder.encode("Password123"))
                .thenReturn("$2a$10$hashedPassword");

        when(userRepository.save(any(User.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        User result = userService.createUser(user);

        // Assert
        assertEquals(
                "$2a$10$hashedPassword",
                result.getPassword()
        );

        verify(passwordEncoder)
                .encode("Password123");

        verify(userRepository)
                .save(any(User.class));
    }

    @Test
    void createUser_shouldNotSavePlainTextPassword() {

        userService = new UserService(
                userRepository,
                passwordEncoder,
                roleRepository
        );

        User user = new User();
        user.setUsername("firass");
        user.setEmail("firass2@test.com");
        user.setPassword("Password123");

        when(userRepository.existsByEmail("firass2@test.com"))
                .thenReturn(false);

        when(passwordEncoder.encode("Password123"))
                .thenReturn("$2a$10$hashedPassword");

        when(userRepository.save(any(User.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        User result = userService.createUser(user);

        assertNotEquals(
                "Password123",
                result.getPassword()
        );
    }
}