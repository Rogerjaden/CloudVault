package com.cloudvault.user.dto;

import java.time.Instant;
import java.util.UUID;

public record UserResponse(
    UUID id,
    String name,
    String email,
    Long storageQuotaBytes,
    Long storageUsedBytes,
    Instant createdAt) {}
