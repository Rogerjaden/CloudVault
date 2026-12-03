package com.cloudvault.sharing.dto;

import com.cloudvault.sharing.enums.SharePermission;
import jakarta.validation.constraints.NotNull;
import java.time.Instant;

public record CreateLinkShareRequest(
        @NotNull SharePermission permission,
        Instant expiresAt) {
}
