package com.cloudvault.security;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.cloudvault.user.enums.Role;
import io.jsonwebtoken.JwtException;
import java.util.Base64;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;

class JWTServiceTest {

    private JWTService jwtService;

    @BeforeEach
    void setUp() {
        String secret = Base64.getEncoder().encodeToString(new byte[32]);
        jwtService = new JWTService(secret, 900000);
    }

    @Test
    void generatedTokenShouldValidateForMatchingUser() {
        String token = jwtService.generateToken("roger@example.com", Role.USER);
        UserDetails userDetails =
                User.withUsername("roger@example.com")
                        .password("encoded-password")
                        .authorities("ROLE_USER")
                        .build();

        assertTrue(jwtService.validateToken(token, userDetails));
        assertTrue(jwtService.extractRole(token).equals("USER"));
    }

    @Test
    void generatedTokenShouldNotValidateForDifferentUser() {
        String token = jwtService.generateToken("roger@example.com", Role.USER);
        UserDetails userDetails =
                User.withUsername("another@example.com")
                        .password("encoded-password")
                        .authorities("ROLE_USER")
                        .build();

        assertFalse(jwtService.validateToken(token, userDetails));
    }

    @Test
    void tamperedTokenShouldBeRejected() {
        String token = jwtService.generateToken("roger@example.com", Role.USER);
        String[] parts = token.split("\\.");
        char firstPayloadCharacter = parts[1].charAt(0);
        String replacement = firstPayloadCharacter == 'a' ? "b" : "a";
        parts[1] = replacement + parts[1].substring(1);
        String tamperedToken = String.join(".", parts);

        assertThrows(JwtException.class, () -> jwtService.extractUserName(tamperedToken));
    }
}
