package com.aicontext.app.storage.repository;

import com.aicontext.app.storage.domain.UploadedFile;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface UploadedFileRepository extends JpaRepository<UploadedFile, UUID> {
    List<UploadedFile> findByProjectIdOrderByCreatedAtDesc(UUID projectId);
}
