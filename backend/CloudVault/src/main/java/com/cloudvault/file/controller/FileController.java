package com.cloudvault.file.controller;

import com.cloudvault.common.dto.RenameRequest;
import com.cloudvault.common.response.ApiResponse;
import com.cloudvault.file.dto.FileDownloadResponse;
import com.cloudvault.file.dto.FileResponse;
import com.cloudvault.file.service.FileService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.nio.charset.StandardCharsets;
import java.util.UUID;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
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
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/files")
@Tag(name = "Files", description = "File upload and management")
public class FileController {

    private final FileService fileService;

    public FileController(FileService fileService) {
        this.fileService = fileService;
    }

    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(
            summary = "Upload a file",
            description =
                    "Uploads a file for the authenticated user. Folder ID is optional; omit it to upload to the root directory.")
    public ResponseEntity<ApiResponse<FileResponse>> upload(
            @RequestPart("file") MultipartFile file,
            @RequestParam(value = "folderId", required = false) UUID folderId,
            Authentication authentication) {
        FileResponse response = fileService.upload(file, folderId, authentication.getName());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("File uploaded successfully", response));
    }

    @GetMapping("/{fileId}/download")
    @Operation(
            summary = "Download a file",
            description = "Downloads a file owned by the authenticated user.")
    public ResponseEntity<Resource> download(
            @PathVariable UUID fileId, Authentication authentication) {
        FileDownloadResponse download = fileService.download(fileId, authentication.getName());

        MediaType mediaType;
        try {
            mediaType = MediaType.parseMediaType(download.mimeType());
        } catch (IllegalArgumentException exception) {
            mediaType = MediaType.APPLICATION_OCTET_STREAM;
        }

        ContentDisposition contentDisposition =
                ContentDisposition.attachment()
                        .filename(download.fileName(), StandardCharsets.UTF_8)
                        .build();

        return ResponseEntity.ok()
                .contentType(mediaType)
                .contentLength(download.sizeBytes())
                .header(HttpHeaders.CONTENT_DISPOSITION, contentDisposition.toString())
                .body(download.resource());
    }

    @PatchMapping("/{fileId}/rename")
    @Operation(
            summary = "Rename a file",
            description = "Updates the display name without changing the stored object.")
    public ResponseEntity<ApiResponse<FileResponse>> rename(
            @PathVariable UUID fileId,
            @Valid @RequestBody RenameRequest request,
            Authentication authentication) {
        FileResponse response = fileService.rename(fileId, request.name(), authentication.getName());
        return ResponseEntity.ok(ApiResponse.success("File renamed successfully", response));
    }

    @GetMapping("/search")
    @Operation(summary = "Search files with pagination")
    public ResponseEntity<ApiResponse<Page<FileResponse>>> search(
            @RequestParam("q") String query,
            @PageableDefault(size = 20, sort = "updatedAt") Pageable pageable,
            Authentication authentication) {
        return ResponseEntity.ok(
                ApiResponse.success(
                        "Files retrieved successfully",
                        fileService.search(query, pageable, authentication.getName())));
    }

    @DeleteMapping("/{fileId}")
    @Operation(summary = "Permanently delete a file")
    public ResponseEntity<ApiResponse<Void>> delete(
            @PathVariable UUID fileId, Authentication authentication) {
        fileService.delete(fileId, authentication.getName());
        return ResponseEntity.ok(ApiResponse.success("File deleted successfully", null));
    }
}
