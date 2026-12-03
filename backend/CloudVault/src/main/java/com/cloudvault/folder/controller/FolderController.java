package com.cloudvault.folder.controller;

import com.cloudvault.common.dto.RenameRequest;
import com.cloudvault.common.response.ApiResponse;
import com.cloudvault.folder.dto.FolderContentsResponse;
import com.cloudvault.folder.dto.FolderCreateRequest;
import com.cloudvault.folder.dto.FolderResponse;
import com.cloudvault.folder.service.FolderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/folders")
@Tag(name = "Folders", description = "Folder creation and navigation")
public class FolderController {

    private final FolderService folderService;

    public FolderController(FolderService folderService) {
        this.folderService = folderService;
    }

    @PostMapping
    @Operation(summary = "Create a folder", description = "Create a root folder or a nested folder.")
    public ResponseEntity<ApiResponse<FolderResponse>> create(
            @Valid @RequestBody FolderCreateRequest request, Authentication authentication) {
        FolderResponse response = folderService.create(request, authentication.getName());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Folder created successfully", response));
    }

    @GetMapping
    @Operation(summary = "List root folders")
    public ResponseEntity<ApiResponse<List<FolderResponse>>> listRootFolders(
            Authentication authentication) {
        return ResponseEntity.ok(
                ApiResponse.success(
                        "Root folders retrieved successfully",
                        folderService.listRootFolders(authentication.getName())));
    }

    @GetMapping("/{folderId}/contents")
    @Operation(
            summary = "List folder contents",
            description = "Returns direct child folders and files.")
    public ResponseEntity<ApiResponse<FolderContentsResponse>> getContents(
            @PathVariable UUID folderId, Authentication authentication) {
        return ResponseEntity.ok(
                ApiResponse.success(
                        "Folder contents retrieved successfully",
                        folderService.getContents(folderId, authentication.getName())));
    }

    @PatchMapping("/{folderId}/rename")
    @Operation(summary = "Rename a folder")
    public ResponseEntity<ApiResponse<FolderResponse>> rename(
            @PathVariable UUID folderId,
            @Valid @RequestBody RenameRequest request,
            Authentication authentication) {
        FolderResponse response =
                folderService.rename(folderId, request.name(), authentication.getName());
        return ResponseEntity.ok(ApiResponse.success("Folder renamed successfully", response));
    }

    @GetMapping("/search")
    @Operation(summary = "Search folders with pagination")
    public ResponseEntity<ApiResponse<Page<FolderResponse>>> search(
            @RequestParam("q") String query,
            @PageableDefault(size = 20, sort = "updatedAt") Pageable pageable,
            Authentication authentication) {
        return ResponseEntity.ok(
                ApiResponse.success(
                        "Folders retrieved successfully",
                        folderService.search(query, pageable, authentication.getName())));
    }

    @DeleteMapping("/{folderId}")
    @Operation(summary = "Permanently delete a folder and its descendants")
    public ResponseEntity<ApiResponse<Void>> delete(
            @PathVariable UUID folderId, Authentication authentication) {
        folderService.delete(folderId, authentication.getName());
        return ResponseEntity.ok(
                ApiResponse.success("Folder and its contents deleted successfully", null));
    }
}
