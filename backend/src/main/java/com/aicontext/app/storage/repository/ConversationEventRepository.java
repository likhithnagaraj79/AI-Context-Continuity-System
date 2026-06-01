package com.aicontext.app.storage.repository;

import com.aicontext.app.storage.domain.ConversationEvent;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ConversationEventRepository extends JpaRepository<ConversationEvent, UUID> {
    List<ConversationEvent> findByConversationIdOrderBySequenceNumAsc(UUID conversationId);

    @Query("SELECT MAX(e.sequenceNum) FROM ConversationEvent e WHERE e.conversation.id = :conversationId")
    Optional<Long> findMaxSequenceNum(UUID conversationId);

    @Query("SELECT e FROM ConversationEvent e WHERE e.conversation.project.id = :projectId ORDER BY e.capturedAt DESC")
    List<ConversationEvent> findRecentByProjectId(UUID projectId, Pageable pageable);
}
