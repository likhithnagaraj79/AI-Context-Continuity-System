package com.aicontext.app.conversation;

import com.aicontext.app.common.exception.ResourceNotFoundException;
import com.aicontext.app.conversation.dto.ConversationResponse;
import com.aicontext.app.conversation.dto.EventResponse;
import com.aicontext.app.storage.repository.ConversationEventRepository;
import com.aicontext.app.storage.repository.ConversationRepository;
import com.aicontext.app.storage.repository.ProjectRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ConversationService {

    private final ConversationRepository conversationRepository;
    private final ConversationEventRepository eventRepository;
    private final ProjectRepository projectRepository;

    public List<ConversationResponse> listByProject(UUID userId, UUID projectId) {
        projectRepository.findByIdAndUserId(projectId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found"));
        return conversationRepository.findByProjectIdOrderByStartedAtDesc(projectId)
                .stream().map(ConversationResponse::from).toList();
    }

    public List<EventResponse> listEvents(UUID userId, UUID conversationId) {
        var conv = conversationRepository.findById(conversationId)
                .orElseThrow(() -> new ResourceNotFoundException("Conversation not found"));
        projectRepository.findByIdAndUserId(conv.getProject().getId(), userId)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found"));
        return eventRepository.findByConversationIdOrderBySequenceNumAsc(conversationId)
                .stream().map(EventResponse::from).toList();
    }
}
