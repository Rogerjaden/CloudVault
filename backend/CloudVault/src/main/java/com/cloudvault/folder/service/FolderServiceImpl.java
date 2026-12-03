package com.cloudvault.folder.service;

import com.cloudvault.common.exception.BadRequestException;
import com.cloudvault.common.exception.ConflictException;
import com.cloudvault.common.exception.ResourceNotFoundException;
import com.cloudvault.file.dto.FileResponse;
import com.cloudvault.file.entity.File;
import com.cloudvault.file.repository.FileRepository;
import com.cloudvault.folder.dto.FolderContentsResponse;
import com.cloudvault.folder.dto.FolderCreateRequest;
import com.cloudvault.folder.dto.FolderResponse;
import com.cloudvault.folder.entity.Folder;
import com.cloudvault.folder.repository.FolderRepository;
import com.cloudvault.sharing.repository.FileShareRepository;
import com.cloudvault.storage.service.StorageService;
import com.cloudvault.user.entity.User;
import com.cloudvault.user.repository.UserRepository;
import java.util.List;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

@Service
public class FolderServiceImpl implements FolderService {

    private static final int MAX_FOLDER_NAME_LENGTH = 255;

    private final FolderRepository folderRepository;
    private final FileRepository fileRepository;
    private final UserRepository userRepository;
    private final FileShareRepository fileShareRepository;
    private final StorageService storageService;

    public FolderServiceImpl(
            FolderRepository folderRepository,
            FileRepository fileRepository,
            UserRepository userRepository,
            FileShareRepository fileShareRepository,
            StorageService storageService) {
        this.folderRepository = folderRepository;
        this.fileRepository = fileRepository;
        this.userRepository = userRepository;
        this.fileShareRepository = fileShareRepository;
        this.storageService = storageService;
    }

    @Override
    @Transactional
    public FolderResponse create(FolderCreateRequest request, String authenticatedEmail) {
        User owner =
                userRepository
                        .findByEmail(authenticatedEmail)
                        .orElseThrow(() -> new ResourceNotFoundException("Authenticated user was not found"));

        String name = normalizeName(request.name());
        Folder parent = null;

        if (request.parentFolderId() != null) {
            parent =
                    folderRepository
                            .findByIdAndOwner_Id(request.parentFolderId(), owner.getId())
                            .orElseThrow(
                                    () ->
                                            new ResourceNotFoundException(
                                                    "Parent folder not found or does not belong to the authenticated user"));
        }

        boolean duplicate =
                parent == null
                        ? folderRepository.existsByNameAndOwner_IdAndParentFolderIsNull(name, owner.getId())
                        : folderRepository.existsByNameAndOwner_IdAndParentFolder_Id(
                                name, owner.getId(), parent.getId());

        if (duplicate) {
            throw new ConflictException("A folder with this name already exists in the same location");
        }

        Folder folder = new Folder();
        folder.setName(name);
        folder.setOwner(owner);
        folder.setParentFolder(parent);

        return toResponse(folderRepository.save(folder));
    }

    @Override
    @Transactional(readOnly = true)
    public List<FolderResponse> listRootFolders(String authenticatedEmail) {
        User owner =
                userRepository
                        .findByEmail(authenticatedEmail)
                        .orElseThrow(() -> new ResourceNotFoundException("Authenticated user was not found"));

        return folderRepository.findAllByOwner_IdAndParentFolderIsNull(owner.getId()).stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public FolderContentsResponse getContents(UUID folderId, String authenticatedEmail) {
        User owner =
                userRepository
                        .findByEmail(authenticatedEmail)
                        .orElseThrow(() -> new ResourceNotFoundException("Authenticated user was not found"));

        Folder folder =
                folderRepository
                        .findByIdAndOwner_Id(folderId, owner.getId())
                        .orElseThrow(() -> new ResourceNotFoundException("Folder not found"));

        List<FolderResponse> folders =
                folderRepository.findAllByOwner_IdAndParentFolder_Id(owner.getId(), folderId).stream()
                        .map(this::toResponse)
                        .toList();

        List<FileResponse> files =
                fileRepository.findAllByOwner_IdAndFolder_Id(owner.getId(), folderId).stream()
                        .map(this::toFileResponse)
                        .toList();

        return new FolderContentsResponse(folder.getId(), folder.getName(), folders, files);
    }

    @Override
    @Transactional
    public FolderResponse rename(UUID folderId, String newName, String authenticatedEmail) {
        User owner =
                userRepository
                        .findByEmail(authenticatedEmail)
                        .orElseThrow(() -> new ResourceNotFoundException("Authenticated user was not found"));

        Folder folder =
                folderRepository
                        .findByIdAndOwner_Id(folderId, owner.getId())
                        .orElseThrow(() -> new ResourceNotFoundException("Folder not found"));

        String normalizedName = normalizeName(newName);
        Folder parent = folder.getParentFolder();

        boolean duplicate =
                parent == null
                        ? folderRepository.existsByNameAndOwner_IdAndParentFolderIsNull(
                                normalizedName, owner.getId())
                        : folderRepository.existsByNameAndOwner_IdAndParentFolder_Id(
                                normalizedName, owner.getId(), parent.getId());

        if (!normalizedName.equals(folder.getName()) && duplicate) {
            throw new ConflictException("A folder with this name already exists in the same location");
        }

        folder.setName(normalizedName);
        return toResponse(folderRepository.save(folder));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<FolderResponse> search(String query, Pageable pageable, String authenticatedEmail) {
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
        return folderRepository
                .findAllByOwner_IdAndNameContainingIgnoreCase(owner.getId(), term, safePageable)
                .map(this::toResponse);
    }

    @Override
    @Transactional
    public void delete(UUID folderId, String authenticatedEmail) {
        User owner =
                userRepository
                        .findByEmailForUpdate(authenticatedEmail)
                        .orElseThrow(() -> new ResourceNotFoundException("Authenticated user was not found"));
        Folder target =
                folderRepository
                        .findByIdAndOwner_Id(folderId, owner.getId())
                        .orElseThrow(() -> new ResourceNotFoundException("Folder not found"));

        List<Folder> allFolders = folderRepository.findAllByOwner_Id(owner.getId());
        java.util.Set<UUID> folderIds = new java.util.HashSet<>();
        folderIds.add(target.getId());

        // Walk the user's folder tree to collect every descendant of the target.
        boolean changed;
        do {
            changed = false;
            for (Folder candidate : allFolders) {
                Folder parent = candidate.getParentFolder();
                if (parent != null
                        && folderIds.contains(parent.getId())
                        && folderIds.add(candidate.getId())) {
                    changed = true;
                }
            }
        } while (changed);

        List<File> filesToDelete =
                fileRepository.findAllByOwner_Id(owner.getId()).stream()
                        .filter(
                                file -> file.getFolder() != null && folderIds.contains(file.getFolder().getId()))
                        .toList();

        List<UUID> fileIds = filesToDelete.stream().map(File::getId).toList();
        List<String> storageKeys = filesToDelete.stream().map(File::getStorageKey).toList();
        long bytesToRelease =
                filesToDelete.stream()
                        .mapToLong(file -> file.getSizeBytes() == null ? 0L : file.getSizeBytes())
                        .sum();

        if (!fileIds.isEmpty()) {
            fileShareRepository.deleteAllByFile_IdIn(fileIds);
            fileRepository.deleteAll(filesToDelete);
        }

        List<Folder> foldersToDelete =
                allFolders.stream()
                        .filter(folder -> folderIds.contains(folder.getId()))
                        .sorted((left, right) -> Integer.compare(folderDepth(right), folderDepth(left)))
                        .toList();
        // Delete deepest descendants first to respect the parent-folder foreign key.
        folderRepository.deleteAll(foldersToDelete);
        long used = owner.getStorageUsedBytes() == null ? 0L : owner.getStorageUsedBytes();
        owner.setStorageUsedBytes(Math.max(0L, used - bytesToRelease));
        userRepository.save(owner);

        registerAfterCommitStorageCleanup(storageKeys);
    }

    private int folderDepth(Folder folder) {
        int depth = 0;
        Folder current = folder;
        while (current.getParentFolder() != null) {
            depth++;
            current = current.getParentFolder();
        }
        return depth;
    }

    private void registerAfterCommitStorageCleanup(List<String> storageKeys) {
        if (storageKeys.isEmpty()) {
            return;
        }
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

    private String normalizeName(String rawName) {
        if (rawName == null || rawName.isBlank()) {
            throw new BadRequestException("Folder name is required");
        }

        String name = rawName.trim();
        if (name.length() > MAX_FOLDER_NAME_LENGTH) {
            throw new BadRequestException("Folder name must not exceed 255 characters");
        }
        if (name.equals(".") || name.equals("..")) {
            throw new BadRequestException("Invalid folder name");
        }
        return name;
    }

    private FolderResponse toResponse(Folder folder) {
        UUID parentId = folder.getParentFolder() == null ? null : folder.getParentFolder().getId();

        return new FolderResponse(
                folder.getId(),
                folder.getName(),
                folder.getOwner().getId(),
                parentId,
                folder.getCreatedAt(),
                folder.getUpdatedAt());
    }

    private FileResponse toFileResponse(File file) {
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
