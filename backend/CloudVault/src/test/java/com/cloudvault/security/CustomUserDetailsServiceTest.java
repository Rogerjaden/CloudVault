package com.cloudvault.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

import com.cloudvault.user.entity.User;
import com.cloudvault.user.enums.Role;
import com.cloudvault.user.repository.UserRepository;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

@ExtendWith(MockitoExtension.class)
class CustomUserDetailsServiceTest {

    @Mock private UserRepository userRepository;

    @InjectMocks private CustomUserDetailsService userDetailsService;

    @Test
    void shouldLoadUserAndCurrentRoleFromRepository() {
        User user = new User();
        user.setEmail("roger@example.com");
        user.setPasswordHash("encoded-password");
        user.setRole(Role.SUPER_ADMIN);
        user.setEnabled(true);
        user.setAccountNonLocked(true);
        user.setAccountNonExpired(true);
        user.setCredentialsNonExpired(true);

        when(userRepository.findByEmailIgnoreCase("roger@example.com")).thenReturn(Optional.of(user));

        UserDetails details = userDetailsService.loadUserByUsername("ROGER@example.com");

        assertEquals("roger@example.com", details.getUsername());
        assertTrue(
                details.getAuthorities().stream()
                        .anyMatch(authority -> authority.getAuthority().equals("ROLE_SUPER_ADMIN")));
        assertTrue(details.isEnabled());
    }

    @Test
    void shouldReflectDisabledAccount() {
        User user = new User();
        user.setEmail("roger@example.com");
        user.setPasswordHash("encoded-password");
        user.setRole(Role.USER);
        user.setEnabled(false);

        when(userRepository.findByEmailIgnoreCase("roger@example.com")).thenReturn(Optional.of(user));

        UserDetails details = userDetailsService.loadUserByUsername("roger@example.com");

        assertFalse(details.isEnabled());
    }

    @Test
    void shouldRejectUnknownEmail() {
        when(userRepository.findByEmailIgnoreCase("missing@example.com")).thenReturn(Optional.empty());

        assertThrows(
                UsernameNotFoundException.class,
                () -> userDetailsService.loadUserByUsername("missing@example.com"));
    }
}
