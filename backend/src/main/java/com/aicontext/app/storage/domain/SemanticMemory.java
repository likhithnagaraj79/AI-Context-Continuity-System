package com.aicontext.app.storage.domain;

import com.aicontext.app.storage.domain.converter.VectorConverter;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

@Entity
@Table(name = "semantic_memories")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class SemanticMemory {

    public enum MemoryType {
        ARCHITECTURE_DECISION, BUG, CONSTRAINT, TODO, CODE_DISCUSSION, CONTEXT
    }

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "project_id", nullable = false)
    private Project project;

    @Enumerated(EnumType.STRING)
    @Column(name = "memory_type", nullable = false, length = 50)
    private MemoryType memoryType;

    @Column(nullable = false, length = 500)
    private String title;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String content;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "source_event_id")
    private ConversationEvent sourceEvent;

    @Convert(converter = VectorConverter.class)
    @Column(columnDefinition = "vector(1536)")
    private float[] embedding;

    @Column(nullable = false)
    private short importance;

    @Column(nullable = false)
    private boolean resolved;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    private Map<String, Object> metadata;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @PrePersist void prePersist() { createdAt = updatedAt = Instant.now(); }
    @PreUpdate void preUpdate() { updatedAt = Instant.now(); }
}
