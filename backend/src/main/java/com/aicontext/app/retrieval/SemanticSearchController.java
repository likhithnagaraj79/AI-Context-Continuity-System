package com.aicontext.app.retrieval;

import com.aicontext.app.common.ApiResponse;
import com.aicontext.app.common.exception.ResourceNotFoundException;
import com.aicontext.app.retrieval.dto.MemoryResponse;
import com.aicontext.app.storage.domain.User;
import com.aicontext.app.storage.repository.ProjectRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/projects/{projectId}/memories")
@RequiredArgsConstructor
public class SemanticSearchController {

    private final SemanticSearchService searchService;
    private final ProjectRepository projectRepository;

    @GetMapping
    public ResponseEntity<ApiResponse<List<MemoryResponse>>> list(
            @AuthenticationPrincipal User user, @PathVariable UUID projectId) {
        verifyAccess(user.getId(), projectId);
        return ResponseEntity.ok(ApiResponse.ok(searchService.getProjectMemories(projectId)));
    }

    @GetMapping("/search")
    public ResponseEntity<ApiResponse<List<MemoryResponse>>> search(
            @AuthenticationPrincipal User user, @PathVariable UUID projectId,
            @RequestParam String q, @RequestParam(defaultValue = "10") int limit) {
        verifyAccess(user.getId(), projectId);
        return ResponseEntity.ok(ApiResponse.ok(searchService.search(projectId, q, Math.min(limit, 50))));
    }

    private void verifyAccess(UUID userId, UUID projectId) {
        projectRepository.findByIdAndUserId(projectId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found"));
    }
}
