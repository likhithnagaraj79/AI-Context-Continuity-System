package com.aicontext.app.reconstruction.dto;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record ContextPackage(
        UUID projectId,
        String projectName,
        String contextText,
        int estimatedTokens,
        List<MemorySummary> memories,
        Instant generatedAt
) {
    public record MemorySummary(String type, String title, int importance) {}
}
