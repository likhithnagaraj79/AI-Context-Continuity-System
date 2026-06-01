package com.aicontext.app.capture.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

public record CaptureEventRequest(
        @NotNull UUID projectId,
        @NotBlank String platform,
        @NotBlank String conversationId,
        String conversationTitle,
        @NotBlank String eventType,
        String content,
        Map<String, Object> metadata,
        Instant capturedAt
) {}
