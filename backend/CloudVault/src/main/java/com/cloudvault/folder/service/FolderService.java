package com.cloudvault.folder.service;

import com.cloudvault.folder.dto.FolderContentsResponse;
import com.cloudvault.folder.dto.FolderCreateRequest;
import com.cloudvault.folder.dto.FolderResponse;
import java.util.List;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface FolderService {
    FolderResponse create(FolderCreateRequest request, String authenticatedEmail);

    List<FolderResponse> listRootFolders(String authenticatedEmail);

    FolderContentsResponse getContents(UUID folderId, String authenticatedEmail);

    FolderResponse rename(UUID folderId, String newName, String authenticatedEmail);

    Page<FolderResponse> search(String query, Pageable pageable, String authenticatedEmail);

    void delete(UUID folderId, String authenticatedEmail);
}
