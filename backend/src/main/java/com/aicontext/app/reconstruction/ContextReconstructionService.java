package com.aicontext.app.reconstruction;

import com.aicontext.app.common.exception.ResourceNotFoundException;
import com.aicontext.app.config.CacheConfig;
import com.aicontext.app.reconstruction.dto.ContextPackage;
import com.aicontext.app.semantic.EmbeddingService;
import com.aicontext.app.storage.domain.ConversationEvent;
import com.aicontext.app.storage.domain.ContextSnapshot;
import com.aicontext.app.storage.domain.Project;
import com.aicontext.app.storage.domain.SemanticMemory;
import com.aicontext.app.storage.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class ContextReconstructionService {

    private static final int DEFAULT_MAX_TOKENS = 16000;
    private static final int CHARS_PER_TOKEN = 4;

    private final ProjectRepository projectRepository;
    private final ConversationEventRepository eventRepository;
    private final SemanticMemoryRepository memoryRepository;
    private final ContextSnapshotRepository snapshotRepository;
    private final EmbeddingService embeddingService;

    @Transactional(readOnly = true)
    @Cacheable(value = CacheConfig.CONTEXT_SNAPSHOTS, key = "#projectId + '-' + #query")
    public ContextPackage reconstruct(UUID userId, UUID projectId, String query, int maxTokens) {
        Project project = projectRepository.findByIdAndUserId(projectId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found"));

        int budget = maxTokens > 0 ? maxTokens : DEFAULT_MAX_TOKENS;
        StringBuilder context = new StringBuilder();
        List<ContextPackage.MemorySummary> memorySummaries = new ArrayList<>();

        context.append("# Project: ").append(project.getName()).append("\n");
        if (project.getDescription() != null) context.append(project.getDescription()).append("\n");
        context.append("\n---\n\n");

        List<SemanticMemory> importantMemories = memoryRepository
                .findByProjectIdAndMinImportance(projectId, (short) 7);
        appendMemoriesSection(context, importantMemories, memorySummaries);

        if (query != null && !query.isBlank()) {
            String vectorStr = embeddingService.toVectorString(embeddingService.embed(query));
            Set<UUID> seen = importantMemories.stream().map(SemanticMemory::getId).collect(Collectors.toSet());
            List<SemanticMemory> relevant = memoryRepository.findSimilar(projectId, vectorStr, 10)
                    .stream().filter(m -> !seen.contains(m.getId())).toList();
            if (!relevant.isEmpty()) {
                context.append("## Related Context\n\n");
                relevant.forEach(m -> {
                    context.append("- **").append(m.getTitle()).append("**: ").append(m.getContent()).append("\n");
                    memorySummaries.add(new ContextPackage.MemorySummary(
                            m.getMemoryType().name(), m.getTitle(), m.getImportance()));
                });
                context.append("\n---\n\n");
            }
        }

        int usedTokens = context.length() / CHARS_PER_TOKEN;
        int remaining = (budget - usedTokens - 500) * CHARS_PER_TOKEN;
        if (remaining > 4000) {
            List<ConversationEvent> recent = eventRepository
                    .findRecentByProjectId(projectId, PageRequest.of(0, 40));
            appendRecentConversations(context, recent, remaining);
        }

        String contextText = context.toString();
        persistSnapshot(project, contextText, contextText.length() / CHARS_PER_TOKEN);

        return new ContextPackage(projectId, project.getName(), contextText,
                contextText.length() / CHARS_PER_TOKEN, memorySummaries, Instant.now());
    }

    private void appendMemoriesSection(StringBuilder sb, List<SemanticMemory> memories,
                                        List<ContextPackage.MemorySummary> summaries) {
        if (memories.isEmpty()) return;
        sb.append("## Key Project Knowledge\n\n");
        memories.stream().collect(Collectors.groupingBy(SemanticMemory::getMemoryType))
                .forEach((type, list) -> {
                    sb.append("### ").append(formatType(type)).append("\n");
                    list.forEach(m -> {
                        sb.append("- **").append(m.getTitle()).append("**: ").append(m.getContent()).append("\n");
                        summaries.add(new ContextPackage.MemorySummary(type.name(), m.getTitle(), m.getImportance()));
                    });
                    sb.append("\n");
                });
        sb.append("---\n\n");
    }

    private void appendRecentConversations(StringBuilder sb, List<ConversationEvent> events, int charBudget) {
        if (events.isEmpty()) return;
        sb.append("## Recent Conversation History\n\n");
        int used = 0;
        List<ConversationEvent> ordered = new ArrayList<>(events);
        Collections.reverse(ordered);
        for (ConversationEvent e : ordered) {
            if (e.getContent() == null) continue;
            String content = e.getContent().length() > 500 ? e.getContent().substring(0, 500) + "..." : e.getContent();
            String line = "[" + (e.getEventType() == ConversationEvent.EventType.USER_MESSAGE ? "You" : "AI") + "] " + content + "\n\n";
            if (used + line.length() > charBudget) break;
            sb.append(line);
            used += line.length();
        }
    }

    private void persistSnapshot(Project project, String content, int tokenCount) {
        try {
            snapshotRepository.save(ContextSnapshot.builder()
                    .project(project).content(content).tokenCount(tokenCount).build());
        } catch (Exception e) {
            log.warn("Failed to persist context snapshot: {}", e.getMessage());
        }
    }

    private String formatType(SemanticMemory.MemoryType type) {
        return switch (type) {
            case ARCHITECTURE_DECISION -> "Architecture Decisions";
            case BUG -> "Bugs & Issues";
            case CONSTRAINT -> "Technical Constraints";
            case TODO -> "TODOs";
            case CODE_DISCUSSION -> "Code Discussions";
            case CONTEXT -> "Context";
        };
    }
}
