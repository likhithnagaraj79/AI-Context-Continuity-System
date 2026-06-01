package com.aicontext.app.conversation.dto;

import com.aicontext.app.storage.domain.ConversationEvent;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

public record EventResponse(UUID id, String eventType, String content,
                             Map<String, Object> metadata, long sequenceNum, Instant capturedAt) {
    public static EventResponse from(ConversationEvent e) {
        return new EventResponse(e.getId(), e.getEventType().name(), e.getContent(),
                e.getMetadata(), e.getSequenceNum(), e.getCapturedAt());
    }
}
