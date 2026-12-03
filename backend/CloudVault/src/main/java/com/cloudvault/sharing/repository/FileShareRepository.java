package com.cloudvault.sharing.repository;

import com.cloudvault.sharing.entity.FileShare;
import com.cloudvault.sharing.enums.ShareType;
import java.util.*;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FileShareRepository extends JpaRepository<FileShare, UUID> {
  List<FileShare> findAllByFile_Id(UUID fileId);

  void deleteAllByFile_IdIn(Collection<UUID> fileIds);

  List<FileShare> findAllByCreatedBy_Id(UUID userId);

  List<FileShare> findAllByRecipient_Id(UUID recipientId);

  Optional<FileShare> findByTokenHash(String tokenHash);

  boolean existsByTokenHash(String tokenHash);

  List<FileShare> findAllByFile_IdAndShareType(UUID fileId, ShareType shareType);

  Optional<FileShare> findByIdAndCreatedBy_Id(UUID id, UUID ownerId);

  List<FileShare> findAllByFile_IdAndRecipient_IdAndShareType(
      UUID fileId, UUID recipientId, ShareType shareType);
}
