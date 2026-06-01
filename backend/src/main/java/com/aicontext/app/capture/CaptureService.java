package com.aicontext.app.capture;

import com.aicontext.app.capture.dto.CaptureEventRequest;
import com.aicontext.app.common.exception.ResourceNotFoundException;
import com.aicontext.app.semantic.SemanticProcessingService;
import com.aicontext.app.storage.domain.Conversation;
import com.aicontext.app.storage.domain.ConversationEvent;
import com.aicontext.app.storage.domain.Project;
import com.aicontext.app.storage.repository.ConversationEventRepository;
import com.aicontext.app.storage.repository.ConversationRepository;
import com.aicontext.app.storage.repository.ProjectRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class CaptureService {

    private final ProjectRepository projectRepository;
    private final ConversationRepository conversationRepository;
    private final ConversationEventRepository eventRepository;
    private final SemanticProcessingService semanticProcessingService;

    @Transactional
    public UUID capture(UUID userId, CaptureEventRequest request) {
        Project project = projectRepository.findByIdAndUserId(request.projectId(), userId)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found"));

        Conversation conversation = conversationRepository
                .findByProjectIdAndExternalId(project.getId(), request.conversationId())
                .orElseGet(() -> conversationRepository.save(Conversation.builder()
                        .project(project).platform(request.platform())
                        .externalId(request.conversationId()).title(request.conversationTitle())
                        .startedAt(request.capturedAt() != null ? request.capturedAt() : Instant.now())
                        .build()));

        if (request.conversationTitle() != null && !request.conversationTitle().equals(conversation.getTitle())) {
            conversation.setTitle(request.conversationTitle());
            conversationRepository.save(conversation);
        }

        long nextSeq = eventRepository.findMaxSequenceNum(conversation.getId()).map(n -> n + 1).orElse(1L);

        ConversationEvent event = eventRepository.save(ConversationEvent.builder()
                .conversation(conversation)
                .eventType(ConversationEvent.EventType.valueOf(request.eventType()))
                .content(request.content())
                .metadata(request.metadata())
                .sequenceNum(nextSeq)
                .capturedAt(request.capturedAt() != null ? request.capturedAt() : Instant.now())
                .build());

        semanticProcessingService.processEventAsync(event.getId(), project.getId());
        return event.getId();
    }
}
