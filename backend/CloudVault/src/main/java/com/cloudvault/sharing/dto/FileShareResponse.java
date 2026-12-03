package com.cloudvault.sharing.dto;

import com.cloudvault.sharing.enums.SharePermission;
import com.cloudvault.sharing.enums.ShareType;
import java.time.Instant;
import java.util.UUID;

public record FileShareResponse(
    UUID id,
    UUID fileId,
    UUID createdByUserId,
    UUID recipientUserId,
    String recipientEmail,
    ShareType shareType,
    SharePermission permission,
    Instant expiresAt,
    Instant revokedAt,
    Instant createdAt) {}
