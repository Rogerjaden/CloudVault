package com.cloudvault.storage.service;

import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;

public interface StorageService {

  /** Stores file content and returns an application-generated storage key. */
  String store(MultipartFile file);

  /** Loads a stored file by its application-generated storage key. */
  Resource loadAsResource(String storageKey);

  /** Deletes a stored file by its application-generated storage key. */
  void delete(String storageKey);
}
