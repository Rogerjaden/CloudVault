package com.cloudvault.sharing.dto;

import com.cloudvault.sharing.enums.SharePermission;
import java.time.Instant;
import java.util.UUID;

public record CreatedLinkShareResponse(
        UUID shareId,
        String token,
        String shareUrl,
        SharePermission permission,
        Instant expiresAt) {
}
