package com.cloudvault.user.controller;

import com.cloudvault.common.response.ApiResponse;
import com.cloudvault.user.dto.UserResponse;
import com.cloudvault.user.entity.User;
import com.cloudvault.user.repository.UserRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
public class UserController {

  private final UserRepository userRepository;

  public UserController(UserRepository userRepository) {
    this.userRepository = userRepository;
  }

  @GetMapping("/me")
  public ResponseEntity<ApiResponse<UserResponse>> getCurrentUser() {

    Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

    String email = authentication.getName();

    User user =
        userRepository.findByEmail(email).orElseThrow(() -> new RuntimeException("User not found"));

    UserResponse response =
        new UserResponse(
            user.getId(),
            user.getName(),
            user.getEmail(),
            user.getStorageQuotaBytes(),
            user.getStorageUsedBytes(),
            user.getCreatedAt());

    return ResponseEntity.ok(ApiResponse.success("User profile retrieved successfully", response));
  }
}
