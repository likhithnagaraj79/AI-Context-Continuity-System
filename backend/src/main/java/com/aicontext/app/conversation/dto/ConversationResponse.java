package com.aicontext.app.conversation.dto;

import com.aicontext.app.storage.domain.Conversation;

import java.time.Instant;
import java.util.UUID;

public record ConversationResponse(UUID id, UUID projectId, String platform, String externalId,
                                    String title, Instant startedAt, Instant endedAt, Instant createdAt) {
    public static ConversationResponse from(Conversation c) {
        return new ConversationResponse(c.getId(), c.getProject().getId(), c.getPlatform(),
                c.getExternalId(), c.getTitle(), c.getStartedAt(), c.getEndedAt(), c.getCreatedAt());
    }
}
