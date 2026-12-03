package com.cloudvault.file.dto;

import java.time.Instant;
import java.util.UUID;

public record FileResponse(
    UUID id,
    String name,
    String mimeType,
    Long sizeBytes,
    String checksum,
    UUID folderId,
    Instant createdAt) {}
