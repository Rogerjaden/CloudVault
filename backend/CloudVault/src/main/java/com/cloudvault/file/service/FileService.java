package com.cloudvault.file.service;

import com.cloudvault.file.dto.FileDownloadResponse;
import com.cloudvault.file.dto.FileResponse;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;

public interface FileService {

  FileResponse upload(MultipartFile multipartFile, UUID folderId, String authenticatedEmail);

  FileDownloadResponse download(UUID fileId, String authenticatedEmail);

  FileResponse rename(UUID fileId, String newName, String authenticatedEmail);

  Page<FileResponse> search(String query, Pageable pageable, String authenticatedEmail);

  void delete(UUID fileId, String authenticatedEmail);
}
