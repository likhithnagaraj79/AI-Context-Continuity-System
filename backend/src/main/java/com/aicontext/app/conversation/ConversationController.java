package com.aicontext.app.conversation;

import com.aicontext.app.common.ApiResponse;
import com.aicontext.app.conversation.dto.ConversationResponse;
import com.aicontext.app.conversation.dto.EventResponse;
import com.aicontext.app.storage.domain.User;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/projects/{projectId}/conversations")
@RequiredArgsConstructor
public class ConversationController {

    private final ConversationService conversationService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<ConversationResponse>>> list(
            @AuthenticationPrincipal User user, @PathVariable UUID projectId) {
        return ResponseEntity.ok(ApiResponse.ok(conversationService.listByProject(user.getId(), projectId)));
    }

    @GetMapping("/{conversationId}/events")
    public ResponseEntity<ApiResponse<List<EventResponse>>> events(
            @AuthenticationPrincipal User user,
            @PathVariable UUID projectId,
            @PathVariable UUID conversationId) {
        return ResponseEntity.ok(ApiResponse.ok(conversationService.listEvents(user.getId(), conversationId)));
    }
}
