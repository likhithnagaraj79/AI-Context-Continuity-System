package com.aicontext.app.retrieval.dto;

import com.aicontext.app.storage.domain.SemanticMemory;

import java.time.Instant;
import java.util.UUID;

public record MemoryResponse(UUID id, String memoryType, String title, String content,
                              short importance, boolean resolved, Instant createdAt) {
    public static MemoryResponse from(SemanticMemory m) {
        return new MemoryResponse(m.getId(), m.getMemoryType().name(), m.getTitle(),
                m.getContent(), m.getImportance(), m.isResolved(), m.getCreatedAt());
    }
}
