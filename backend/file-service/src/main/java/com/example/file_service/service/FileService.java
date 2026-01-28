package com.example.file_service.service;

import com.example.file_service.exception.BadRequestException;
import com.example.file_service.model.ProcessedFileRecord;
import com.example.file_service.repo.InMemoryFileRepository;
import org.slf4j.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.Instant;
import java.util.UUID;

@Service
public class FileService {
    private static final Logger log = LoggerFactory.getLogger(FileService.class);

    private final InMemoryFileRepository repo;
    private final Path uploadDir;

    public FileService(InMemoryFileRepository repo, @Value("${app.upload-dir:uploads}") String uploadDir) {
        this.repo = repo;
        this.uploadDir = Paths.get(uploadDir);
    }

    //only .txt and .csv allowed
    public boolean isAllowedFile(String filename) {
        if (filename == null) return false;
        String lower = filename.toLowerCase().trim();
        return lower.endsWith(".txt") || lower.endsWith(".csv");
    }

    // Returns file extension (txt/csv) or throws error
    private String getExtensionOrThrow(String filename) {
        if (filename == null || !filename.contains(".")) {
            throw new BadRequestException("File must have a valid name with an extension.");
        }
        String ext = filename.substring(filename.lastIndexOf('.') + 1).toLowerCase().trim();
        if (!ext.equals("txt") && !ext.equals("csv")) {
            throw new BadRequestException("Only .txt and .csv files are allowed.");
        }
        return ext;
    }

    // Process file to count lines and words 
    public Counts processFile(InputStream inputStream, String extension) {
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8))) {
            long lines = 0;
            long words = 0;

            String line;
            while ((line = reader.readLine()) != null) {
                lines++;

                // Count words/tokens.
                // For txt: split by whitespace
                // For csv: split by commas OR whitespace
                String normalized = line.trim();
                if (normalized.isEmpty()) continue;

                String[] tokens;
                if ("csv".equals(extension)) {
                    tokens = normalized.split("[,\\s]+");
                } else {
                    tokens = normalized.split("\\s+");
                }

                for (String t : tokens) {
                    if (!t.isBlank()) words++;
                }
            }

            return new Counts(lines, words);
        } catch (IOException e) {
            throw new BadRequestException("Could not read file content.");
        }
    }

    // Save processed data to an in-memory database
    public ProcessedFileRecord saveToDatabase(ProcessedFileRecord record) {
        return repo.save(record);
    }

    // Validate, store, process and save metadata 
    public ProcessedFileRecord uploadAndProcess(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BadRequestException("Uploaded file is empty.");
        }

        String filename = file.getOriginalFilename();
        if (!isAllowedFile(filename)) {
            throw new BadRequestException("Only .txt and .csv files are allowed.");
        }

        String extension = getExtensionOrThrow(filename);

        log.info("Upload received: name={}, size={} bytes", filename, file.getSize());

        // Ensure upload directory exists
        try {
            Files.createDirectories(uploadDir);
        } catch (IOException e) {
            log.error("Failed to create upload directory: {}", uploadDir, e);
            throw new RuntimeException("Server could not prepare storage.");
        }

        UUID id = UUID.randomUUID();
        Path storedPath = uploadDir.resolve(id + "-" + sanitizeFilename(filename));

        log.info("Storing file to disk: {}", storedPath);
        try {
            Files.copy(file.getInputStream(), storedPath, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            log.error("Failed to store file", e);
            throw new RuntimeException("Server could not store the file.");
        }

        log.info("Processing started: id={}", id);
        Counts counts;
        try (InputStream is = Files.newInputStream(storedPath)) {
            counts = processFile(is, extension);
        } catch (IOException e) {
            log.error("Failed to re-open stored file for processing", e);
            throw new RuntimeException("Server could not process the file.");
        }
        log.info("Processing finished: id={}, lines={}, words={}", id, counts.lines, counts.words);

        ProcessedFileRecord record = new ProcessedFileRecord(
                id,
                filename,
                extension,
                file.getSize(),
                counts.lines,
                counts.words,
                Instant.now(),
                storedPath.toString()
        );

        return saveToDatabase(record);
    }

    private String sanitizeFilename(String filename) {
        // prevent weird path characters
        return filename.replaceAll("[^a-zA-Z0-9._-]", "_");
    }

    public record Counts(long lines, long words) {}
}

