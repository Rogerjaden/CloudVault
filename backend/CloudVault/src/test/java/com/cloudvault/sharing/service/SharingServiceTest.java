package com.cloudvault.sharing.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.cloudvault.common.exception.ResourceNotFoundException;
import com.cloudvault.file.entity.File;
import com.cloudvault.file.repository.FileRepository;
import com.cloudvault.sharing.entity.FileShare;
import com.cloudvault.sharing.enums.SharePermission;
import com.cloudvault.sharing.enums.ShareType;
import com.cloudvault.sharing.repository.FileShareRepository;
import com.cloudvault.storage.service.StorageService;
import com.cloudvault.user.repository.UserRepository;
import com.cloudvault.user.entity.User;
import com.cloudvault.sharing.dto.ReceivedShareResponse;
import java.util.List;
import java.util.UUID;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.HexFormat;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SharingServiceTest {
    @Mock FileRepository files;
    @Mock FileShareRepository shares;
    @Mock UserRepository users;
    @Mock StorageService storage;
    SharingService service;
    private static final String TOKEN = "test-share-token-that-is-long-enough";

    @BeforeEach
    void setUp() {
        service = new SharingService(files, shares, users, storage, "http://localhost:8080");
    }

    @Test
    void invalidTokenDoesNotRevealFile() {
        when(shares.findByTokenHash(hash(TOKEN))).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> service.accessLink(TOKEN));
        verifyNoInteractions(files, storage);
    }

    @Test
    void expiredLinkIsRejected() {
        FileShare share = share(Instant.now().minusSeconds(30), null, SharePermission.VIEW);
        when(shares.findByTokenHash(hash(TOKEN))).thenReturn(Optional.of(share));
        assertThrows(ResourceNotFoundException.class, () -> service.accessLink(TOKEN));
    }

    @Test
    void revokedLinkIsRejected() {
        FileShare share = share(null, Instant.now(), SharePermission.VIEW);
        when(shares.findByTokenHash(hash(TOKEN))).thenReturn(Optional.of(share));
        assertThrows(ResourceNotFoundException.class, () -> service.accessLink(TOKEN));
    }

    @Test
    void viewOnlyLinkCannotDownload() {
        FileShare share = share(null, null, SharePermission.VIEW);
        when(shares.findByTokenHash(hash(TOKEN))).thenReturn(Optional.of(share));
        assertThrows(ResourceNotFoundException.class, () -> service.downloadLink(TOKEN));
        verifyNoInteractions(storage);
    }

    @Test
    void validViewLinkReturnsOnlyFileMetadata() {
        File file = new File();
        file.setName("shared.pdf");
        file.setMimeType("application/pdf");
        file.setSizeBytes(123L);
        FileShare share = share(null, null, SharePermission.VIEW);
        share.setFile(file);
        when(shares.findByTokenHash(hash(TOKEN))).thenReturn(Optional.of(share));
        assertEquals("shared.pdf", service.accessLink(TOKEN).name());
        verifyNoInteractions(storage);
    }

    @Test
    void receivedSharesReturnsOnlyActiveEmailSharesForCurrentRecipient() {
        User recipient = new User();
        recipient.setId(UUID.randomUUID());
        recipient.setEmail("recipient@example.com");
        when(users.findByEmailIgnoreCase("recipient@example.com")).thenReturn(Optional.of(recipient));

        User owner = new User();
        owner.setId(UUID.randomUUID());
        owner.setName("File Owner");
        owner.setEmail("owner@example.com");

        File file = new File();
        file.setId(UUID.randomUUID());
        file.setName("shared.pdf");
        file.setMimeType("application/pdf");
        file.setSizeBytes(2048L);

        FileShare activeEmailShare = new FileShare();
        activeEmailShare.setId(UUID.randomUUID());
        activeEmailShare.setFile(file);
        activeEmailShare.setCreatedBy(owner);
        activeEmailShare.setRecipient(recipient);
        activeEmailShare.setShareType(ShareType.USER);
        activeEmailShare.setPermission(SharePermission.DOWNLOAD);
        activeEmailShare.setCreatedAt(Instant.now());

        FileShare expiredShare = new FileShare();
        expiredShare.setShareType(ShareType.USER);
        expiredShare.setExpiresAt(Instant.now().minusSeconds(10));

        FileShare revokedShare = new FileShare();
        revokedShare.setShareType(ShareType.USER);
        revokedShare.setRevokedAt(Instant.now());

        FileShare publicLink = new FileShare();
        publicLink.setShareType(ShareType.LINK);

        when(shares.findAllByRecipient_Id(recipient.getId()))
                .thenReturn(List.of(activeEmailShare, expiredShare, revokedShare, publicLink));

        List<ReceivedShareResponse> result = service.receivedShares("recipient@example.com");

        assertEquals(1, result.size());
        assertEquals("shared.pdf", result.get(0).fileName());
        assertEquals("owner@example.com", result.get(0).ownerEmail());
        assertEquals(SharePermission.DOWNLOAD, result.get(0).permission());
    }


    @Test
    void viewPermissionAllowsInlinePreviewButNotDownload() {
        User recipient = new User();
        recipient.setId(UUID.randomUUID());
        recipient.setEmail("recipient@example.com");
        when(users.findByEmailIgnoreCase("recipient@example.com")).thenReturn(Optional.of(recipient));

        UUID fileId = UUID.randomUUID();
        File file = new File();
        file.setId(fileId);
        file.setName("photo.png");
        file.setMimeType("image/png");
        file.setSizeBytes(123L);
        file.setStorageKey("private-storage-key");

        FileShare emailShare = new FileShare();
        emailShare.setFile(file);
        emailShare.setRecipient(recipient);
        emailShare.setShareType(ShareType.USER);
        emailShare.setPermission(SharePermission.VIEW);

        when(shares.findAllByFile_IdAndRecipient_IdAndShareType(
                any(), eq(recipient.getId()), eq(ShareType.USER)))
                .thenReturn(List.of(emailShare));

        org.springframework.core.io.Resource resource =
                new org.springframework.core.io.ByteArrayResource(new byte[] {1, 2, 3});
        when(storage.loadAsResource("private-storage-key")).thenReturn(resource);

        assertEquals(resource, service.previewEmail(fileId, "recipient@example.com").resource());
        assertThrows(
                ResourceNotFoundException.class,
                () -> service.downloadEmail(fileId, "recipient@example.com"));
    }

    private FileShare share(Instant expires, Instant revoked, SharePermission permission) {
        FileShare share = new FileShare();
        share.setShareType(ShareType.LINK);
        share.setExpiresAt(expires);
        share.setRevokedAt(revoked);
        share.setPermission(permission);
        File file = new File();
        file.setName("private.pdf");
        file.setMimeType("application/pdf");
        file.setSizeBytes(100L);
        share.setFile(file);
        return share;
    }

    private String hash(String value) {
        try {
            return HexFormat.of()
                    .formatHex(
                            MessageDigest.getInstance("SHA-256").digest(value.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception exception) {
            throw new IllegalStateException(exception);
        }
    }
}
