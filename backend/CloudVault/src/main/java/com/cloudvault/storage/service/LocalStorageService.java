package com.cloudvault.storage.service;

import com.cloudvault.storage.exception.StorageException;
import jakarta.annotation.PostConstruct;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class LocalStorageService implements StorageService {

  private final Path rootLocation;

  public LocalStorageService(
      @Value("${app.storage.location:./storage/uploads}") String storageLocation) {
    this.rootLocation = Paths.get(storageLocation).toAbsolutePath().normalize();
  }

  @PostConstruct
  public void initializeStorage() {
    try {
      Files.createDirectories(rootLocation);
    } catch (IOException exception) {
      throw new StorageException("Could not initialize file storage", exception);
    }
  }

  @Override
  public String store(MultipartFile file) {
    if (file == null || file.isEmpty()) {
      throw new StorageException("Cannot store an empty file");
    }

    String storageKey = UUID.randomUUID().toString();
    Path destination = resolveStoragePath(storageKey);

    try (InputStream inputStream = file.getInputStream()) {
      // No REPLACE_EXISTING: a generated key must never overwrite an existing file.
      Files.copy(inputStream, destination);
      return storageKey;
    } catch (IOException exception) {
      throw new StorageException("Failed to store uploaded file", exception);
    }
  }

  @Override
  public Resource loadAsResource(String storageKey) {
    Path filePath = resolveStoragePath(storageKey);

    try {
      Resource resource = new UrlResource(filePath.toUri());
      if (resource.exists() && resource.isReadable()) {
        return resource;
      }
      throw new StorageException("Stored file does not exist or is not readable");
    } catch (IOException exception) {
      throw new StorageException("Could not read stored file", exception);
    }
  }

  @Override
  public void delete(String storageKey) {
    Path filePath = resolveStoragePath(storageKey);
    try {
      Files.deleteIfExists(filePath);
    } catch (IOException exception) {
      throw new StorageException("Could not delete stored file", exception);
    }
  }

  private Path resolveStoragePath(String storageKey) {
    if (storageKey == null
        || !storageKey.matches(
            "[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}")) {
      throw new StorageException("Invalid storage key");
    }

    Path resolvedPath = rootLocation.resolve(storageKey).normalize();
    if (!resolvedPath.startsWith(rootLocation)) {
      throw new StorageException("Invalid storage path");
    }
    return resolvedPath;
  }
}
