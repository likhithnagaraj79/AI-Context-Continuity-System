package com.aicontext.app.storage.repository;

import com.aicontext.app.storage.domain.Conversation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ConversationRepository extends JpaRepository<Conversation, UUID> {
    List<Conversation> findByProjectIdOrderByStartedAtDesc(UUID projectId);
    Optional<Conversation> findByProjectIdAndExternalId(UUID projectId, String externalId);
}
