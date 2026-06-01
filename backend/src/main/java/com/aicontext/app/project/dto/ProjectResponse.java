package com.aicontext.app.project.dto;

import com.aicontext.app.storage.domain.Project;

import java.time.Instant;
import java.util.UUID;

public record ProjectResponse(UUID id, String name, String description, String platform,
                               Instant createdAt, Instant updatedAt) {
    public static ProjectResponse from(Project p) {
        return new ProjectResponse(p.getId(), p.getName(), p.getDescription(),
                p.getPlatform(), p.getCreatedAt(), p.getUpdatedAt());
    }
}
