package com.cloudvault.sharing.controller;

import com.cloudvault.common.response.ApiResponse;
import com.cloudvault.file.dto.FileDownloadResponse;
import com.cloudvault.file.dto.FileResponse;
import com.cloudvault.sharing.dto.CreateEmailShareRequest;
import com.cloudvault.sharing.dto.CreateLinkShareRequest;
import com.cloudvault.sharing.dto.CreatedLinkShareResponse;
import com.cloudvault.sharing.dto.FileShareResponse;
import com.cloudvault.sharing.dto.ReceivedShareResponse;
import com.cloudvault.sharing.service.SharingService;
import jakarta.validation.Valid;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.UUID;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class SharingController {
    private final SharingService sharingService;

    public SharingController(SharingService sharingService) {
        this.sharingService = sharingService;
    }

    @PostMapping("/files/{fileId}/shares/email")
    public ResponseEntity<ApiResponse<FileShareResponse>> createEmailShare(
            @PathVariable UUID fileId,
            @Valid @RequestBody CreateEmailShareRequest request,
            Authentication authentication) {
        FileShareResponse result =
                sharingService.createEmailShare(fileId, request, authentication.getName());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("File shared successfully", result));
    }

    @PostMapping("/files/{fileId}/shares/link")
    public ResponseEntity<ApiResponse<CreatedLinkShareResponse>> createLinkShare(
            @PathVariable UUID fileId,
            @Valid @RequestBody CreateLinkShareRequest request,
            Authentication authentication) {
        CreatedLinkShareResponse result =
                sharingService.createLinkShare(fileId, request, authentication.getName());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Sharing link created successfully", result));
    }

    @GetMapping("/files/{fileId}/shares")
    public ResponseEntity<ApiResponse<List<FileShareResponse>>> listShares(
            @PathVariable UUID fileId, Authentication authentication) {
        return ResponseEntity.ok(ApiResponse.success(
                "Shares retrieved successfully",
                sharingService.list(fileId, authentication.getName())));
    }

    @DeleteMapping("/shares/{shareId}")
    public ResponseEntity<ApiResponse<Void>> revokeShare(
            @PathVariable UUID shareId, Authentication authentication) {
        sharingService.revoke(shareId, authentication.getName());
        return ResponseEntity.ok(ApiResponse.success("Share revoked successfully", null));
    }

    @GetMapping("/shares/received")
    public ResponseEntity<ApiResponse<List<ReceivedShareResponse>>> receivedShares(
            Authentication authentication) {
        return ResponseEntity.ok(ApiResponse.success(
                "Received shares retrieved successfully",
                sharingService.receivedShares(authentication.getName())));
    }

    @GetMapping("/shared/{token}")
    public ResponseEntity<ApiResponse<FileResponse>> accessPublicLink(@PathVariable String token) {
        return ResponseEntity.ok(ApiResponse.success(
                "Shared file retrieved successfully", sharingService.accessLink(token)));
    }

    @GetMapping("/shared/{token}/download")
    public ResponseEntity<org.springframework.core.io.Resource> downloadPublicLink(
            @PathVariable String token) {
        return downloadResponse(sharingService.downloadLink(token));
    }

    @GetMapping("/shared/email/{fileId}")
    public ResponseEntity<ApiResponse<FileResponse>> accessEmailShare(
            @PathVariable UUID fileId, Authentication authentication) {
        return ResponseEntity.ok(ApiResponse.success(
                "Shared file retrieved successfully",
                sharingService.accessEmail(fileId, authentication.getName())));
    }

    @GetMapping("/shared/email/{fileId}/preview")
    public ResponseEntity<org.springframework.core.io.Resource> previewEmailShare(
            @PathVariable UUID fileId, Authentication authentication) {
        return inlineResponse(sharingService.previewEmail(fileId, authentication.getName()));
    }

    @GetMapping("/shared/email/{fileId}/download")
    public ResponseEntity<org.springframework.core.io.Resource> downloadEmailShare(
            @PathVariable UUID fileId, Authentication authentication) {
        return downloadResponse(sharingService.downloadEmail(fileId, authentication.getName()));
    }

    private ResponseEntity<org.springframework.core.io.Resource> inlineResponse(
            FileDownloadResponse download) {
        String mime = download.mimeType() == null ? "" : download.mimeType().toLowerCase();
        boolean safeInline = mime.startsWith("image/jpeg")
                || mime.startsWith("image/png")
                || mime.startsWith("image/gif")
                || mime.startsWith("image/webp")
                || mime.equals("application/pdf")
                || mime.startsWith("audio/")
                || mime.startsWith("video/")
                || mime.equals("text/plain");
        MediaType mediaType;
        try {
            mediaType = safeInline ? MediaType.parseMediaType(mime) : MediaType.APPLICATION_OCTET_STREAM;
        } catch (IllegalArgumentException exception) {
            mediaType = MediaType.APPLICATION_OCTET_STREAM;
        }
        ContentDisposition disposition = ContentDisposition.inline()
                .filename(download.fileName(), StandardCharsets.UTF_8)
                .build();
        return ResponseEntity.ok()
                .contentType(mediaType)
                .contentLength(download.sizeBytes())
                .header(HttpHeaders.CONTENT_DISPOSITION, disposition.toString())
                .header("X-Content-Type-Options", "nosniff")
                .body(download.resource());
    }

    private ResponseEntity<org.springframework.core.io.Resource> downloadResponse(
            FileDownloadResponse download) {
        MediaType mediaType;
        try {
            mediaType = MediaType.parseMediaType(download.mimeType());
        } catch (IllegalArgumentException exception) {
            mediaType = MediaType.APPLICATION_OCTET_STREAM;
        }
        ContentDisposition disposition = ContentDisposition.attachment()
                .filename(download.fileName(), StandardCharsets.UTF_8)
                .build();
        return ResponseEntity.ok()
                .contentType(mediaType)
                .contentLength(download.sizeBytes())
                .header(HttpHeaders.CONTENT_DISPOSITION, disposition.toString())
                .body(download.resource());
    }
}
