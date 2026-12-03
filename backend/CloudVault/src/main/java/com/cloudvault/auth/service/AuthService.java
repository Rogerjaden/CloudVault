package com.cloudvault.auth.service;

import com.cloudvault.auth.dto.AuthResponse;
import com.cloudvault.auth.dto.LoginRequest;
import com.cloudvault.common.exception.ConflictException;
import com.cloudvault.security.JWTService;
import com.cloudvault.user.dto.UserRegistrationRequest;
import com.cloudvault.user.dto.UserResponse;
import com.cloudvault.user.entity.User;
import com.cloudvault.user.enums.Role;
import com.cloudvault.user.repository.UserRepository;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JWTService jwtService;
    private final long defaultStorageQuotaBytes;

    public AuthService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            AuthenticationManager authenticationManager,
            JWTService jwtService,
            @Value("${cloudvault.storage.default-quota-bytes:5368709120}")
            long defaultStorageQuotaBytes) {
        if (defaultStorageQuotaBytes <= 0) {
            throw new IllegalArgumentException("Default storage quota must be greater than zero");
        }

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.defaultStorageQuotaBytes = defaultStorageQuotaBytes;
    }

    @Transactional
    public UserResponse register(UserRegistrationRequest request) {
        String email = normalizeEmail(request.email());

        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new ConflictException("An account with this email already exists");
        }

        if (request.password().getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new IllegalArgumentException("Password must not exceed 72 UTF-8 bytes");
        }

        User user = new User();
        user.setName(request.name().trim());
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setRole(Role.USER);
        user.setStorageQuotaBytes(defaultStorageQuotaBytes);
        user.setStorageUsedBytes(0L);
        user.setEnabled(true);
        user.setAccountNonLocked(true);
        user.setAccountNonExpired(true);
        user.setCredentialsNonExpired(true);

        return toUserResponse(userRepository.save(user));
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        String email = normalizeEmail(request.email());

        Authentication authentication =
                authenticationManager.authenticate(
                        new UsernamePasswordAuthenticationToken(email, request.password()));

        User user =
                userRepository
                        .findByEmailIgnoreCase(authentication.getName())
                        .orElseThrow(() -> new IllegalStateException("Authenticated user could not be loaded"));

        String token = jwtService.generateToken(user.getEmail(), user.getRole());
        long expiresInSeconds = jwtService.getAccessTokenExpirationMs() / 1000;

        return new AuthResponse(token, "Bearer", expiresInSeconds, toUserResponse(user));
    }

    private String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }

    private UserResponse toUserResponse(User user) {
        return new UserResponse(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getStorageQuotaBytes(),
                user.getStorageUsedBytes(),
                user.getCreatedAt());
    }
}
