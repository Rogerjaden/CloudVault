package com.cloudvault.folder.dto;

import com.cloudvault.file.dto.FileResponse;
import java.util.List;
import java.util.UUID;

public record FolderContentsResponse(
        UUID folderId,
        String folderName,
        List<FolderResponse> folders,
        List<FileResponse> files) {
}
