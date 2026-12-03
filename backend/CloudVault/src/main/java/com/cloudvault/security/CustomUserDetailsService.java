package com.cloudvault.security;

import com.cloudvault.user.entity.User;
import com.cloudvault.user.repository.UserRepository;
import java.util.Locale;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CustomUserDetailsService implements UserDetailsService {

  private final UserRepository userRepository;

  public CustomUserDetailsService(UserRepository userRepository) {
    this.userRepository = userRepository;
  }

  @Override
  @Transactional(readOnly = true)
  public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
    String normalizedEmail = email.trim().toLowerCase(Locale.ROOT);

    User user =
        userRepository
            .findByEmailIgnoreCase(normalizedEmail)
            .orElseThrow(() -> new UsernameNotFoundException("User not found"));

    return org.springframework.security.core.userdetails.User.withUsername(user.getEmail())
        .password(user.getPasswordHash())
        .authorities("ROLE_" + user.getRole().name())
        .disabled(!user.isEnabled())
        .accountLocked(!user.isAccountNonLocked())
        .accountExpired(!user.isAccountNonExpired())
        .credentialsExpired(!user.isCredentialsNonExpired())
        .build();
  }
}
