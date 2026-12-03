package com.cloudvault.sharing.dto;

import com.cloudvault.sharing.enums.SharePermission;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;
import java.time.Instant;

public record CreateEmailShareRequest(
        @NotNull @Email String email,
        @NotNull SharePermission permission,
        Instant expiresAt) {
}
