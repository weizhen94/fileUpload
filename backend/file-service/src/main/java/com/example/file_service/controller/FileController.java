package com.example.file_service.controller;

import com.example.file_service.dto.UploadResponse;
import com.example.file_service.exception.BadRequestException;
import com.example.file_service.model.ProcessedFileRecord;
import com.example.file_service.repo.InMemoryFileRepository;
import com.example.file_service.service.FileService;
import org.slf4j.*;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/files")
//@CrossOrigin(origins = "http://localhost:4200") // Angular dev server
public class FileController {
    private static final Logger log = LoggerFactory.getLogger(FileController.class);

    private final FileService fileService;
    private final InMemoryFileRepository repo;

    public FileController(FileService fileService, InMemoryFileRepository repo) {
        this.fileService = fileService;
        this.repo = repo;
    }

    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public UploadResponse upload(@RequestPart("file") MultipartFile file) {
        log.info("API /upload called");
        ProcessedFileRecord record = fileService.uploadAndProcess(file);

        return new UploadResponse(
                record.getId(),
                record.getOriginalFilename(),
                record.getExtension(),
                record.getSizeBytes(),
                record.getLineCount(),
                record.getWordCount(),
                record.getUploadedAt()
        );
    }

    @GetMapping("/{id}")
    public UploadResponse getById(@PathVariable("id") UUID id) {
        ProcessedFileRecord record = repo.findById(id)
                .orElseThrow(() -> new BadRequestException("Record not found."));
        return new UploadResponse(
                record.getId(),
                record.getOriginalFilename(),
                record.getExtension(),
                record.getSizeBytes(),
                record.getLineCount(),
                record.getWordCount(),
                record.getUploadedAt()
        );
    }

    @GetMapping
    public List<UploadResponse> listAll() {
        return repo.findAll().stream()
                .sorted(Comparator.comparing(ProcessedFileRecord::getUploadedAt).reversed())
                .map(r -> new UploadResponse(r.getId(), r.getOriginalFilename(), r.getExtension(),
                        r.getSizeBytes(), r.getLineCount(), r.getWordCount(), r.getUploadedAt()))
                .collect(Collectors.toList());
    }
}

