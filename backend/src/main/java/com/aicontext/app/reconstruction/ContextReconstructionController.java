package com.aicontext.app.reconstruction;

import com.aicontext.app.common.ApiResponse;
import com.aicontext.app.reconstruction.dto.ContextPackage;
import com.aicontext.app.storage.domain.User;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/projects/{projectId}/context")
@RequiredArgsConstructor
public class ContextReconstructionController {

    private final ContextReconstructionService reconstructionService;

    @GetMapping
    public ResponseEntity<ApiResponse<ContextPackage>> reconstruct(
            @AuthenticationPrincipal User user,
            @PathVariable UUID projectId,
            @RequestParam(required = false) String query,
            @RequestParam(defaultValue = "16000") int maxTokens) {
        return ResponseEntity.ok(ApiResponse.ok(
                reconstructionService.reconstruct(user.getId(), projectId, query, maxTokens)));
    }
}
