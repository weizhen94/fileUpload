package com.example.file_service.model;

import java.time.Instant;
import java.util.UUID;

public class ProcessedFileRecord {
    private final UUID id;
    private final String originalFilename;
    private final String extension;
    private final long sizeBytes;
    private final long lineCount;
    private final long wordCount;
    private final Instant uploadedAt;
    private final String storedPath; // where we saved the file on disk (optional)

    public ProcessedFileRecord(UUID id, String originalFilename, String extension, long sizeBytes,
                               long lineCount, long wordCount, Instant uploadedAt, String storedPath) {
        this.id = id;
        this.originalFilename = originalFilename;
        this.extension = extension;
        this.sizeBytes = sizeBytes;
        this.lineCount = lineCount;
        this.wordCount = wordCount;
        this.uploadedAt = uploadedAt;
        this.storedPath = storedPath;
    }

    public UUID getId() { return id; }
    public String getOriginalFilename() { return originalFilename; }
    public String getExtension() { return extension; }
    public long getSizeBytes() { return sizeBytes; }
    public long getLineCount() { return lineCount; }
    public long getWordCount() { return wordCount; }
    public Instant getUploadedAt() { return uploadedAt; }
    public String getStoredPath() { return storedPath; }
}
