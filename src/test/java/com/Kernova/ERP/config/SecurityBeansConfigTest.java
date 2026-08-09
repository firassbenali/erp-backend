package com.Kernova.ERP.config;

import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.*;

class SecurityBeansConfigTest {

    private final PasswordEncoder passwordEncoder =
            new SecurityBeansConfig().passwordEncoder();

    @Test
    void passwordEncoder_shouldEncodePassword() {

        String rawPassword = "Password123";

        String encodedPassword =
                passwordEncoder.encode(rawPassword);

        assertNotEquals(
                rawPassword,
                encodedPassword
        );

        assertTrue(
                passwordEncoder.matches(
                        rawPassword,
                        encodedPassword
                )
        );
    }
    @Test
    void passwordEncoder_shouldRejectWrongPassword() {

        String encodedPassword =
                passwordEncoder.encode("Password123");

        assertFalse(
                passwordEncoder.matches(
                        "WrongPassword",
                        encodedPassword
                )
        );
    }
}