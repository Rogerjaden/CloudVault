package com.cloudvault.folder.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.UUID;

public record FolderCreateRequest(
    @NotBlank(message = "Folder name is required") @Size(max = 255) String name,
    UUID parentFolderId) {}
