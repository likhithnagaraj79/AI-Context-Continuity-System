package com.aicontext.app.capture;

import com.aicontext.app.capture.dto.CaptureEventRequest;
import com.aicontext.app.common.ApiResponse;
import com.aicontext.app.storage.domain.User;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/events")
@RequiredArgsConstructor
public class CaptureController {

    private final CaptureService captureService;

    @PostMapping
    public ResponseEntity<ApiResponse<UUID>> capture(
            @AuthenticationPrincipal User user, @Valid @RequestBody CaptureEventRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok(captureService.capture(user.getId(), request)));
    }
}
