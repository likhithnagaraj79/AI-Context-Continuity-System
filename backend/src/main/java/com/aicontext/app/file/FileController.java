package com.aicontext.app.file;

import com.aicontext.app.common.ApiResponse;
import com.aicontext.app.common.exception.ResourceNotFoundException;
import com.aicontext.app.storage.domain.UploadedFile;
import com.aicontext.app.storage.domain.User;
import com.aicontext.app.storage.repository.ProjectRepository;
import com.aicontext.app.storage.repository.UploadedFileRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/projects/{projectId}/files")
@RequiredArgsConstructor
public class FileController {

    private final FileStorageService fileStorageService;
    private final UploadedFileRepository uploadedFileRepository;
    private final ProjectRepository projectRepository;

    @PostMapping
    public ResponseEntity<ApiResponse<Map<String, Object>>> upload(
            @AuthenticationPrincipal User user,
            @PathVariable UUID projectId,
            @RequestParam("file") MultipartFile file) {
        var project = projectRepository.findByIdAndUserId(projectId, user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Project not found"));
        String key = "projects/" + projectId + "/" + UUID.randomUUID() + "_" + file.getOriginalFilename();
        fileStorageService.upload(key, file);
        UploadedFile record = uploadedFileRepository.save(UploadedFile.builder()
                .project(project).originalName(file.getOriginalFilename())
                .contentType(file.getContentType()).sizeBytes(file.getSize()).storageKey(key).build());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok(Map.of("id", record.getId(),
                        "url", fileStorageService.getPresignedUrl(key),
                        "name", file.getOriginalFilename())));
    }

    @GetMapping("/{fileId}/url")
    public ResponseEntity<ApiResponse<String>> getUrl(
            @AuthenticationPrincipal User user,
            @PathVariable UUID projectId,
            @PathVariable UUID fileId) {
        projectRepository.findByIdAndUserId(projectId, user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Project not found"));
        UploadedFile file = uploadedFileRepository.findById(fileId)
                .orElseThrow(() -> new ResourceNotFoundException("File not found"));
        return ResponseEntity.ok(ApiResponse.ok(fileStorageService.getPresignedUrl(file.getStorageKey())));
    }
}
