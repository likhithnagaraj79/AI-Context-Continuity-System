package com.aicontext.app.semantic;

import com.aicontext.app.config.CacheConfig;
import com.aicontext.app.storage.domain.ConversationEvent;
import com.aicontext.app.storage.domain.Project;
import com.aicontext.app.storage.domain.SemanticMemory;
import com.aicontext.app.storage.repository.ConversationEventRepository;
import com.aicontext.app.storage.repository.ProjectRepository;
import com.aicontext.app.storage.repository.SemanticMemoryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class SemanticProcessingService {

    private final ConversationEventRepository eventRepository;
    private final SemanticMemoryRepository memoryRepository;
    private final ProjectRepository projectRepository;
    private final EmbeddingService embeddingService;
    private final MemoryExtractionService memoryExtractionService;

    @Async("semanticProcessingExecutor")
    @Transactional
    @CacheEvict(value = {CacheConfig.SEMANTIC_MEMORIES, CacheConfig.CONTEXT_SNAPSHOTS}, allEntries = true)
    public void processEventAsync(UUID eventId, UUID projectId) {
        try {
            ConversationEvent event = eventRepository.findById(eventId).orElse(null);
            if (event == null || event.getContent() == null || event.getContent().isBlank()) return;
            Project project = projectRepository.findById(projectId).orElse(null);
            if (project == null) return;

            if (event.getEventType() == ConversationEvent.EventType.AI_RESPONSE) {
                for (var extracted : memoryExtractionService.extract(event.getContent())) {
                    float[] embedding = embeddingService.embed(extracted.title() + " " + extracted.content());
                    memoryRepository.save(SemanticMemory.builder()
                            .project(project).memoryType(parseType(extracted.type()))
                            .title(extracted.title()).content(extracted.content())
                            .sourceEvent(event).embedding(embedding)
                            .importance((short) Math.min(10, Math.max(1, extracted.importance())))
                            .resolved(extracted.resolved()).build());
                }
            }

            if (event.getEventType() == ConversationEvent.EventType.USER_MESSAGE) {
                memoryRepository.save(SemanticMemory.builder()
                        .project(project).memoryType(SemanticMemory.MemoryType.CONTEXT)
                        .title("User query").content(event.getContent())
                        .sourceEvent(event).embedding(embeddingService.embed(event.getContent()))
                        .importance((short) 3).resolved(false).build());
            }
        } catch (Exception e) {
            log.error("Semantic processing failed for event {}: {}", eventId, e.getMessage(), e);
        }
    }

    private SemanticMemory.MemoryType parseType(String type) {
        try { return SemanticMemory.MemoryType.valueOf(type); }
        catch (Exception e) { return SemanticMemory.MemoryType.CONTEXT; }
    }
}
