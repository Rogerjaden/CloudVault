package com.cloudvault.sharing.dto;

import com.cloudvault.sharing.enums.SharePermission;
import java.time.Instant;
import java.util.UUID;

/** Safe recipient-facing representation of a file shared with the authenticated user. */
public record ReceivedShareResponse(
        UUID shareId,
        UUID fileId,
        String fileName,
        String mimeType,
        Long sizeBytes,
        String ownerName,
        String ownerEmail,
        SharePermission permission,
        Instant sharedAt,
        Instant expiresAt) {}
