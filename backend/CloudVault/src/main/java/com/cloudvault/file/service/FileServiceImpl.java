package com.cloudvault.file.service;

import com.cloudvault.common.exception.BadRequestException;
import com.cloudvault.common.exception.ResourceNotFoundException;
import com.cloudvault.file.dto.FileDownloadResponse;
import com.cloudvault.file.dto.FileResponse;
import com.cloudvault.file.entity.File;
import com.cloudvault.file.repository.FileRepository;
import com.cloudvault.folder.entity.Folder;
import com.cloudvault.folder.repository.FolderRepository;
import com.cloudvault.sharing.repository.FileShareRepository;
import com.cloudvault.storage.service.StorageService;
import com.cloudvault.user.entity.User;
import com.cloudvault.user.repository.UserRepository;
import java.io.IOException;
import java.io.InputStream;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.multipart.MultipartFile;

@Service
public class FileServiceImpl implements FileService {

  private static final long DEFAULT_MAX_FILE_SIZE = 100L * 1024 * 1024;
  private static final int MAX_FILENAME_LENGTH = 255;

  private final FileRepository fileRepository;
  private final UserRepository userRepository;
  private final FolderRepository folderRepository;
  private final StorageService storageService;
  private final FileShareRepository fileShareRepository;
  private final long maxFileSize;

  public FileServiceImpl(
      FileRepository fileRepository,
      UserRepository userRepository,
      FolderRepository folderRepository,
      StorageService storageService,
      FileShareRepository fileShareRepository,
      @Value("${app.storage.max-file-size-bytes:104857600}") long maxFileSize) {
    this.fileRepository = fileRepository;
    this.userRepository = userRepository;
    this.folderRepository = folderRepository;
    this.storageService = storageService;
    this.fileShareRepository = fileShareRepository;
    this.maxFileSize = maxFileSize > 0 ? maxFileSize : DEFAULT_MAX_FILE_SIZE;
  }

  @Override
  @Transactional
  public FileResponse upload(
      MultipartFile multipartFile, UUID folderId, String authenticatedEmail) {
    validateUpload(multipartFile);

    // Lock the user's row so concurrent uploads cannot both spend the same quota.
    User owner =
        userRepository
            .findByEmailForUpdate(authenticatedEmail)
            .orElseThrow(() -> new ResourceNotFoundException("Authenticated user was not found"));

    long currentUsed = owner.getStorageUsedBytes() == null ? 0L : owner.getStorageUsedBytes();
    long quota = owner.getStorageQuotaBytes() == null ? 0L : owner.getStorageQuotaBytes();
    long incomingSize = multipartFile.getSize();

    if (incomingSize > quota - currentUsed) {
      throw new BadRequestException("Storage quota exceeded");
    }

    Folder folder = null;
    if (folderId != null) {
      folder =
          folderRepository
              .findByIdAndOwner_Id(folderId, owner.getId())
              .orElseThrow(
                  () ->
                      new ResourceNotFoundException(
                          "Folder not found or does not belong to the authenticated user"));
    }

    String originalFilename = extractSafeFilename(multipartFile.getOriginalFilename());
    String mimeType = multipartFile.getContentType();
    if (mimeType == null || mimeType.isBlank()) {
      mimeType = "application/octet-stream";
    }

    String checksum = calculateSha256(multipartFile);
    String storageKey = storageService.store(multipartFile);
    registerRollbackCleanup(storageKey);

    File entity = new File();
    entity.setName(originalFilename);
    entity.setOwner(owner);
    entity.setFolder(folder);
    entity.setStorageKey(storageKey);
    entity.setMimeType(mimeType);
    entity.setSizeBytes(incomingSize);
    entity.setChecksum(checksum);

    File saved = fileRepository.save(entity);
    owner.setStorageUsedBytes(currentUsed + incomingSize);
    userRepository.save(owner);

    return toResponse(saved);
  }

  @Override
  @Transactional(readOnly = true)
  public FileDownloadResponse download(UUID fileId, String authenticatedEmail) {
    // 1. Find the authenticated user
    User owner =
        userRepository
            .findByEmail(authenticatedEmail)
            .orElseThrow(() -> new ResourceNotFoundException("Authenticated user was not found"));

    // 2. Find the file and verify ownership
    File file =
        fileRepository
            .findByIdAndOwner_Id(fileId, owner.getId())
            .orElseThrow(() -> new ResourceNotFoundException("File not found"));

    // 3. Load the physical file from storage
    Resource resource = storageService.loadAsResource(file.getStorageKey());

    // 4. Return file and its metadata
    return new FileDownloadResponse(
        resource, file.getName(), file.getMimeType(), file.getSizeBytes());
  }

  @Override
  @Transactional
  public FileResponse rename(UUID fileId, String newName, String authenticatedEmail) {
    User owner =
        userRepository
            .findByEmail(authenticatedEmail)
            .orElseThrow(() -> new ResourceNotFoundException("Authenticated user was not found"));

    File file =
        fileRepository
            .findByIdAndOwner_Id(fileId, owner.getId())
            .orElseThrow(() -> new ResourceNotFoundException("File not found"));

    String normalizedName = normalizeDisplayName(newName);
    Folder folder = file.getFolder();

    boolean duplicate =
        folder == null
            ? fileRepository.existsByNameAndOwner_IdAndFolderIsNull(normalizedName, owner.getId())
            : fileRepository.existsByNameAndOwner_IdAndFolder_Id(
                normalizedName, owner.getId(), folder.getId());

    if (!normalizedName.equals(file.getName()) && duplicate) {
      throw new com.cloudvault.common.exception.ConflictException(
          "A file with this name already exists in the same location");
    }

    file.setName(normalizedName);
    return toResponse(fileRepository.save(file));
  }

  @Override
  @Transactional(readOnly = true)
  public Page<FileResponse> search(String query, Pageable pageable, String authenticatedEmail) {
    User owner =
        userRepository
            .findByEmail(authenticatedEmail)
            .orElseThrow(() -> new ResourceNotFoundException("Authenticated user was not found"));
    String term = query == null ? "" : query.trim();
    if (term.isEmpty()) {
      throw new BadRequestException("Search query must not be empty");
    }
    Pageable safePageable =
        PageRequest.of(
            pageable.getPageNumber(), Math.min(pageable.getPageSize(), 100), pageable.getSort());
    return fileRepository
        .findAllByOwner_IdAndNameContainingIgnoreCase(owner.getId(), term, safePageable)
        .map(this::toResponse);
  }

  @Override
  @Transactional
  public void delete(UUID fileId, String authenticatedEmail) {
    User owner =
        userRepository
            .findByEmailForUpdate(authenticatedEmail)
            .orElseThrow(() -> new ResourceNotFoundException("Authenticated user was not found"));
    File file =
        fileRepository
            .findByIdAndOwner_Id(fileId, owner.getId())
            .orElseThrow(() -> new ResourceNotFoundException("File not found"));

    fileShareRepository.deleteAllByFile_IdIn(java.util.List.of(fileId));
    long used = owner.getStorageUsedBytes() == null ? 0L : owner.getStorageUsedBytes();
    owner.setStorageUsedBytes(
        Math.max(0L, used - (file.getSizeBytes() == null ? 0L : file.getSizeBytes())));
    userRepository.save(owner);
    String storageKey = file.getStorageKey();
    fileRepository.delete(file);

    registerAfterCommitStorageCleanup(java.util.List.of(storageKey));
  }

  private void registerAfterCommitStorageCleanup(java.util.List<String> storageKeys) {
    if (!TransactionSynchronizationManager.isSynchronizationActive()) {
      throw new IllegalStateException("No active transaction synchronization for storage cleanup");
    }
    TransactionSynchronizationManager.registerSynchronization(
        new TransactionSynchronization() {
          @Override
          public void afterCommit() {
            for (String key : storageKeys) {
              try {
                storageService.delete(key);
              } catch (RuntimeException exception) {
                // Physical cleanup failures must be logged and reconciled by a future job.
                System.err.println(
                    "CloudVault storage cleanup failed for key "
                        + key
                        + ": "
                        + exception.getMessage());
              }
            }
          }
        });
  }

  private String normalizeDisplayName(String rawName) {
    if (rawName == null || rawName.isBlank()) {
      throw new BadRequestException("Filename is required");
    }
    String name = rawName.trim();
    if (name.equals(".") || name.equals("..") || name.contains("/") || name.contains("\\")) {
      throw new BadRequestException("Invalid filename");
    }
    if (name.length() > MAX_FILENAME_LENGTH) {
      throw new BadRequestException("Filename must not exceed 255 characters");
    }
    return name;
  }

  private void validateUpload(MultipartFile file) {
    if (file == null || file.isEmpty()) {
      throw new BadRequestException("Please select a non-empty file");
    }
    if (file.getSize() > maxFileSize) {
      throw new BadRequestException("File exceeds the maximum allowed upload size");
    }
    extractSafeFilename(file.getOriginalFilename());
  }

  private String extractSafeFilename(String originalFilename) {
    if (originalFilename == null || originalFilename.isBlank()) {
      throw new BadRequestException("Filename is required");
    }

    // Treat both slash styles as separators, regardless of the client's operating system.
    String normalized = originalFilename.replace('\\', '/');
    String filename = normalized.substring(normalized.lastIndexOf('/') + 1).trim();

    if (filename.isBlank() || filename.equals(".") || filename.equals("..")) {
      throw new BadRequestException("Invalid filename");
    }
    if (filename.length() > MAX_FILENAME_LENGTH) {
      throw new BadRequestException("Filename must not exceed 255 characters");
    }
    return filename;
  }

  private String calculateSha256(MultipartFile file) {
    try {
      MessageDigest digest = MessageDigest.getInstance("SHA-256");
      byte[] buffer = new byte[8192];
      try (InputStream inputStream = file.getInputStream()) {
        int bytesRead;
        while ((bytesRead = inputStream.read(buffer)) != -1) {
          digest.update(buffer, 0, bytesRead);
        }
      }
      return HexFormat.of().formatHex(digest.digest());
    } catch (NoSuchAlgorithmException exception) {
      throw new IllegalStateException("SHA-256 algorithm is unavailable", exception);
    } catch (IOException exception) {
      throw new BadRequestException("Could not read uploaded file");
    }
  }

  private void registerRollbackCleanup(String storageKey) {
    if (!TransactionSynchronizationManager.isSynchronizationActive()) {
      // @Transactional should make synchronization active; fail safely if configuration changes.
      storageService.delete(storageKey);
      throw new IllegalStateException("No active transaction synchronization for file upload");
    }

    TransactionSynchronizationManager.registerSynchronization(
        new TransactionSynchronization() {
          @Override
          public void afterCompletion(int status) {
            if (status != STATUS_COMMITTED) {
              try {
                storageService.delete(storageKey);
              } catch (RuntimeException ignored) {
                // A scheduled storage reconciliation job can handle any remaining orphan.
              }
            }
          }
        });
  }

  private FileResponse toResponse(File file) {
    UUID folderId = file.getFolder() == null ? null : file.getFolder().getId();
    return new FileResponse(
        file.getId(),
        file.getName(),
        file.getMimeType(),
        file.getSizeBytes(),
        file.getChecksum(),
        folderId,
        file.getCreatedAt());
  }
}
