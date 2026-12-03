package com.cloudvault.sharing.service;

import com.cloudvault.common.exception.BadRequestException;
import com.cloudvault.common.exception.ResourceNotFoundException;
import com.cloudvault.file.dto.FileDownloadResponse;
import com.cloudvault.file.dto.FileResponse;
import com.cloudvault.file.entity.File;
import com.cloudvault.file.repository.FileRepository;
import com.cloudvault.sharing.dto.CreateEmailShareRequest;
import com.cloudvault.sharing.dto.CreateLinkShareRequest;
import com.cloudvault.sharing.dto.CreatedLinkShareResponse;
import com.cloudvault.sharing.dto.FileShareResponse;
import com.cloudvault.sharing.dto.ReceivedShareResponse;
import com.cloudvault.sharing.entity.FileShare;
import com.cloudvault.sharing.enums.SharePermission;
import com.cloudvault.sharing.enums.ShareType;
import com.cloudvault.sharing.repository.FileShareRepository;
import com.cloudvault.storage.service.StorageService;
import com.cloudvault.user.entity.User;
import com.cloudvault.user.repository.UserRepository;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SharingService {
    private final FileRepository files;
    private final FileShareRepository shares;
    private final UserRepository users;
    private final StorageService storage;
    private final String publicBaseUrl;

    public SharingService(
            FileRepository files,
            FileShareRepository shares,
            UserRepository users,
            StorageService storage,
            @Value("${app.sharing.public-base-url:http://localhost:8080}") String publicBaseUrl) {
        this.files = files;
        this.shares = shares;
        this.users = users;
        this.storage = storage;
        this.publicBaseUrl = publicBaseUrl.replaceAll("/$", "");
    }

    @Transactional
    public FileShareResponse createEmailShare(
            UUID fileId, CreateEmailShareRequest req, String email) {
        User owner = user(email);
        File file = ownedFile(fileId, owner);
        String target = req.email().trim().toLowerCase(Locale.ROOT);
        if (target.equalsIgnoreCase(owner.getEmail())) {
            throw new BadRequestException("You already own this file");
        }
        User recipient =
                users
                        .findByEmailIgnoreCase(target)
                        .orElseThrow(
                                () -> new ResourceNotFoundException("Recipient must have a CloudVault account"));
        validateExpiry(req.expiresAt());
        FileShare share = new FileShare();
        share.setFile(file);
        share.setCreatedBy(owner);
        share.setRecipient(recipient);
        share.setRecipientEmail(target);
        share.setShareType(ShareType.USER);
        share.setPermission(req.permission());
        share.setExpiresAt(req.expiresAt());
        return toResponse(shares.save(share));
    }

    @Transactional
    public CreatedLinkShareResponse createLinkShare(
            UUID fileId, CreateLinkShareRequest req, String email) {
        User owner = user(email);
        File file = ownedFile(fileId, owner);
        validateExpiry(req.expiresAt());
        String token;
        String hash;
        do {
            token = randomToken();
            hash = sha256(token);
        } while (shares.existsByTokenHash(hash));
        FileShare share = new FileShare();
        share.setFile(file);
        share.setCreatedBy(owner);
        share.setShareType(ShareType.LINK);
        share.setPermission(req.permission());
        share.setTokenHash(hash);
        share.setExpiresAt(req.expiresAt());
        share = shares.save(share);
        return new CreatedLinkShareResponse(
                share.getId(),
                token,
                publicBaseUrl + "/api/shared/" + token,
                share.getPermission(),
                share.getExpiresAt());
    }

    @Transactional(readOnly = true)
    public List<FileShareResponse> list(UUID fileId, String email) {
        User owner = user(email);
        ownedFile(fileId, owner);
        return shares.findAllByFile_Id(fileId).stream().map(this::toResponse).toList();
    }

    /**
     * Returns only active email shares addressed to the authenticated user.
     * Private storage details are deliberately excluded from this DTO.
     */
    @Transactional(readOnly = true)
    public List<ReceivedShareResponse> receivedShares(String email) {
        User recipient = user(email);
        return shares.findAllByRecipient_Id(recipient.getId()).stream()
                .filter(share -> share.getShareType() == ShareType.USER)
                .filter(this::active)
                .map(share -> new ReceivedShareResponse(
                        share.getId(),
                        share.getFile().getId(),
                        share.getFile().getName(),
                        share.getFile().getMimeType(),
                        share.getFile().getSizeBytes(),
                        share.getCreatedBy().getName(),
                        share.getCreatedBy().getEmail(),
                        share.getPermission(),
                        share.getCreatedAt(),
                        share.getExpiresAt()))
                .toList();
    }

    @Transactional
    public void revoke(UUID shareId, String email) {
        User owner = user(email);
        FileShare share =
                shares
                        .findByIdAndCreatedBy_Id(shareId, owner.getId())
                        .orElseThrow(() -> new ResourceNotFoundException("Share not found"));
        if (share.getRevokedAt() == null) {
            share.setRevokedAt(Instant.now());
        }
    }

    @Transactional(readOnly = true)
    public FileResponse accessLink(String token) {
        return toFileResponse(validShare(token, ShareType.LINK, null, SharePermission.VIEW).getFile());
    }

    @Transactional(readOnly = true)
    public FileDownloadResponse downloadLink(String token) {
        FileShare share = validShare(token, ShareType.LINK, null, SharePermission.DOWNLOAD);
        return download(share.getFile());
    }

    @Transactional(readOnly = true)
    public FileResponse accessEmail(UUID fileId, String email) {
        User recipient = user(email);
        FileShare share = emailShare(fileId, recipient, SharePermission.VIEW);
        return toFileResponse(share.getFile());
    }

    @Transactional(readOnly = true)
    public FileDownloadResponse previewEmail(UUID fileId, String email) {
        User recipient = user(email);
        FileShare share = emailShare(fileId, recipient, SharePermission.VIEW);
        return download(share.getFile());
    }

    @Transactional(readOnly = true)
    public FileDownloadResponse downloadEmail(UUID fileId, String email) {
        User recipient = user(email);
        FileShare share = emailShare(fileId, recipient, SharePermission.DOWNLOAD);
        return download(share.getFile());
    }

    private FileShare emailShare(UUID fileId, User recipient, SharePermission needed) {
        return shares
                .findAllByFile_IdAndRecipient_IdAndShareType(fileId, recipient.getId(), ShareType.USER)
                .stream()
                .filter(this::active)
                .filter(share -> allows(share.getPermission(), needed))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Shared file not found"));
    }

    private FileShare validShare(String token, ShareType type, UUID ignored, SharePermission needed) {
        if (token == null || token.isBlank() || token.length() > 256) {
            throw new ResourceNotFoundException("Shared file not found");
        }
        return shares
                .findByTokenHash(sha256(token))
                .filter(share -> share.getShareType() == type)
                .filter(this::active)
                .filter(share -> allows(share.getPermission(), needed))
                .orElseThrow(() -> new ResourceNotFoundException("Shared file not found"));
    }

    private boolean active(FileShare share) {
        return share.getRevokedAt() == null
                && (share.getExpiresAt() == null || share.getExpiresAt().isAfter(Instant.now()));
    }

    private boolean allows(SharePermission actual, SharePermission needed) {
        return switch (needed) {
            case VIEW -> true;
            case DOWNLOAD ->
                    actual == SharePermission.DOWNLOAD
                            || actual == SharePermission.EDIT
                            || actual == SharePermission.SHARE;
            case EDIT -> actual == SharePermission.EDIT || actual == SharePermission.SHARE;
            case SHARE -> actual == SharePermission.SHARE;
        };
    }

    private void validateExpiry(Instant expiry) {
        if (expiry != null && !expiry.isAfter(Instant.now())) {
            throw new BadRequestException("Expiry must be in the future");
        }
    }

    private User user(String email) {
        return users
                .findByEmailIgnoreCase(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    private File ownedFile(UUID id, User owner) {
        return files
                .findByIdAndOwner_Id(id, owner.getId())
                .orElseThrow(() -> new ResourceNotFoundException("File not found"));
    }

    private FileDownloadResponse download(File file) {
        return new FileDownloadResponse(
                storage.loadAsResource(file.getStorageKey()),
                file.getName(),
                file.getMimeType() == null ? "application/octet-stream" : file.getMimeType(),
                file.getSizeBytes());
    }

    private FileResponse toFileResponse(File file) {
        return new FileResponse(
                file.getId(),
                file.getName(),
                file.getMimeType(),
                file.getSizeBytes(),
                file.getChecksum(),
                file.getFolder() == null ? null : file.getFolder().getId(),
                file.getCreatedAt());
    }

    private FileShareResponse toResponse(FileShare share) {
        return new FileShareResponse(
                share.getId(),
                share.getFile().getId(),
                share.getCreatedBy().getId(),
                share.getRecipient() == null ? null : share.getRecipient().getId(),
                share.getRecipientEmail(),
                share.getShareType(),
                share.getPermission(),
                share.getExpiresAt(),
                share.getRevokedAt(),
                share.getCreatedAt());
    }

    private String randomToken() {
        byte[] bytes = new byte[32];
        new SecureRandom().nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private String sha256(String value) {
        try {
            return HexFormat.of()
                    .formatHex(
                            MessageDigest.getInstance("SHA-256").digest(value.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256 unavailable", exception);
        }
    }
}
