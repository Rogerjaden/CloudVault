package com.cloudvault.file.dto;

import org.springframework.core.io.Resource;

public record FileDownloadResponse(
    Resource resource, String fileName, String mimeType, long sizeBytes) {}
