package com.cloudvault.folder.repository;

import com.cloudvault.folder.entity.Folder;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FolderRepository extends JpaRepository<Folder, UUID> {

  List<Folder> findAllByOwner_Id(UUID ownerId);

  List<Folder> findAllByOwner_IdAndParentFolderIsNull(UUID ownerId);

  List<Folder> findAllByOwner_IdAndParentFolder_Id(UUID ownerId, UUID parentFolderId);

  Optional<Folder> findByIdAndOwner_Id(UUID folderId, UUID ownerId);

  boolean existsByNameAndOwner_IdAndParentFolder_Id(String name, UUID ownerId, UUID parentFolderId);

  boolean existsByNameAndOwner_IdAndParentFolderIsNull(String name, UUID ownerId);

  Page<Folder> findAllByOwner_IdAndNameContainingIgnoreCase(
      UUID ownerId, String name, Pageable pageable);
}
