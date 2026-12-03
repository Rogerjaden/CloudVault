package com.cloudvault.folder.dto;

import java.time.Instant;
import java.util.UUID;

public record FolderResponse(
    UUID id,
    String name,
    UUID ownerId,
    UUID parentFolderId,
    Instant createdAt,
    Instant updatedAt) {}
