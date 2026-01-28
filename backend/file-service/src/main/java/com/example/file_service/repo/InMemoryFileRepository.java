package com.example.file_service.repo;

import com.example.file_service.model.ProcessedFileRecord;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Component;

@Component
public class InMemoryFileRepository {
    private final Map<UUID, ProcessedFileRecord> store = new ConcurrentHashMap<>();

    public ProcessedFileRecord save(ProcessedFileRecord record) {
        store.put(record.getId(), record);
        return record;
    }

    public Optional<ProcessedFileRecord> findById(UUID id) {
        return Optional.ofNullable(store.get(id));
    }

    public List<ProcessedFileRecord> findAll() {
        return new ArrayList<>(store.values());
    }
}
