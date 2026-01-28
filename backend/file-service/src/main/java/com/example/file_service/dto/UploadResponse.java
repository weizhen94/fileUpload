package com.example.file_service.dto;

import java.time.Instant;
import java.util.UUID;

public class UploadResponse {
    public UUID id;
    public String filename;
    public String extension;
    public long sizeBytes;
    public long lineCount;
    public long wordCount;
    public Instant uploadedAt;

    public UploadResponse(UUID id, String filename, String extension, long sizeBytes,
                          long lineCount, long wordCount, Instant uploadedAt) {
        this.id = id;
        this.filename = filename;
        this.extension = extension;
        this.sizeBytes = sizeBytes;
        this.lineCount = lineCount;
        this.wordCount = wordCount;
        this.uploadedAt = uploadedAt;
    }
}
