package com.aicontext.app.storage.repository;

import com.aicontext.app.storage.domain.ContextSnapshot;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ContextSnapshotRepository extends JpaRepository<ContextSnapshot, UUID> {
    List<ContextSnapshot> findByProjectIdOrderByCreatedAtDesc(UUID projectId, Pageable pageable);
}
