package com.aicontext.app.storage.repository;

import com.aicontext.app.storage.domain.SemanticMemory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.UUID;

public interface SemanticMemoryRepository extends JpaRepository<SemanticMemory, UUID> {

    List<SemanticMemory> findByProjectIdAndResolvedFalseOrderByImportanceDesc(UUID projectId);

    @Query("SELECT m FROM SemanticMemory m WHERE m.project.id = :projectId AND m.importance >= :minImportance ORDER BY m.importance DESC")
    List<SemanticMemory> findByProjectIdAndMinImportance(UUID projectId, short minImportance);

    @Query(value = "SELECT * FROM semantic_memories WHERE project_id = :projectId AND embedding IS NOT NULL ORDER BY embedding <=> cast(:embedding AS vector) LIMIT :limit", nativeQuery = true)
    List<SemanticMemory> findSimilar(UUID projectId, String embedding, int limit);
}
