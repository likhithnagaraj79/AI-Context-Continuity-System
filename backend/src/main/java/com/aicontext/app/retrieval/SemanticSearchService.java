package com.aicontext.app.retrieval;

import com.aicontext.app.config.CacheConfig;
import com.aicontext.app.retrieval.dto.MemoryResponse;
import com.aicontext.app.semantic.EmbeddingService;
import com.aicontext.app.storage.repository.SemanticMemoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class SemanticSearchService {

    private final SemanticMemoryRepository memoryRepository;
    private final EmbeddingService embeddingService;

    public List<MemoryResponse> search(UUID projectId, String query, int limit) {
        String vectorStr = embeddingService.toVectorString(embeddingService.embed(query));
        return memoryRepository.findSimilar(projectId, vectorStr, limit)
                .stream().map(MemoryResponse::from).toList();
    }

    @Cacheable(value = CacheConfig.SEMANTIC_MEMORIES, key = "#projectId")
    public List<MemoryResponse> getProjectMemories(UUID projectId) {
        return memoryRepository.findByProjectIdAndResolvedFalseOrderByImportanceDesc(projectId)
                .stream().map(MemoryResponse::from).toList();
    }
}
