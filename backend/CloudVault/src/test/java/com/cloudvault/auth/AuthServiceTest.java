package com.cloudvault.auth;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.cloudvault.auth.service.AuthService;
import com.cloudvault.security.JWTService;
import com.cloudvault.user.dto.UserRegistrationRequest;
import com.cloudvault.user.entity.User;
import com.cloudvault.user.enums.Role;
import com.cloudvault.user.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.crypto.password.PasswordEncoder;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock private UserRepository userRepository;

    @Mock private PasswordEncoder passwordEncoder;

    @Mock private AuthenticationManager authenticationManager;

    @Mock private JWTService jwtService;

    @Test
    void registrationAlwaysCreatesRegularUser() {
        AuthService authService =
                new AuthService(
                        userRepository, passwordEncoder, authenticationManager, jwtService, 5_368_709_120L);

        when(userRepository.existsByEmailIgnoreCase("roger@example.com")).thenReturn(false);
        when(passwordEncoder.encode("StrongPassword123")).thenReturn("encoded-password");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        authService.register(
                new UserRegistrationRequest("Roger Jaden", "ROGER@example.com", "StrongPassword123"));

        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(userCaptor.capture());

        User savedUser = userCaptor.getValue();
        assertEquals(Role.USER, savedUser.getRole());
        assertEquals("roger@example.com", savedUser.getEmail());
        assertEquals("encoded-password", savedUser.getPasswordHash());
        assertEquals(5_368_709_120L, savedUser.getStorageQuotaBytes());
    }
}
