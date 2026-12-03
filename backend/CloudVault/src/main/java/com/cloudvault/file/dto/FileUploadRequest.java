package com.cloudvault.file.dto;

import jakarta.validation.constraints.Size;
import java.util.UUID;

public record FileUploadRequest(
    @Size(max = 255, message = "File name cannot exceed 255 characters") String name,
    UUID folderId) {}
