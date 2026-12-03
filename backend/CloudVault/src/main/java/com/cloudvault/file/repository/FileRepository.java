package com.cloudvault.file.repository;

import com.cloudvault.file.entity.File;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FileRepository extends JpaRepository<File, UUID> {

  List<File> findAllByOwner_Id(UUID ownerId);

  List<File> findAllByOwner_IdAndFolder_Id(UUID ownerId, UUID folderId);

  List<File> findAllByOwner_IdAndFolderIsNull(UUID ownerId);

  Optional<File> findByIdAndOwner_Id(UUID fileId, UUID ownerId);

  Optional<File> findByStorageKey(String storageKey);

  boolean existsByStorageKey(String storageKey);

  boolean existsByNameAndOwner_IdAndFolder_Id(String name, UUID ownerId, UUID folderId);

  boolean existsByNameAndOwner_IdAndFolderIsNull(String name, UUID ownerId);

  Page<com.cloudvault.file.entity.File> findAllByOwner_IdAndNameContainingIgnoreCase(
      UUID ownerId, String name, Pageable pageable);
}
