-- Enable pgvector extension
CREATE EXTENSION IF NOT EXISTS vector;
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

-- Users table
CREATE TABLE users (
    id          UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    email       VARCHAR(255) NOT NULL UNIQUE,
    password    VARCHAR(255) NOT NULL,
    display_name VARCHAR(255),
    created_at  TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at  TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- Projects table
CREATE TABLE projects (
    id          UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    user_id     UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    name        VARCHAR(255) NOT NULL,
    description TEXT,
    platform    VARCHAR(50),
    created_at  TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at  TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- Conversations table
CREATE TABLE conversations (
    id           UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    project_id   UUID NOT NULL REFERENCES projects(id) ON DELETE CASCADE,
    platform     VARCHAR(50) NOT NULL,
    external_id  VARCHAR(255),
    title        VARCHAR(500),
    started_at   TIMESTAMPTZ NOT NULL,
    ended_at     TIMESTAMPTZ,
    created_at   TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    UNIQUE (project_id, external_id)
);

-- Conversation events (immutable append-only)
CREATE TABLE conversation_events (
    id              UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    conversation_id UUID NOT NULL REFERENCES conversations(id) ON DELETE CASCADE,
    event_type      VARCHAR(50) NOT NULL,  -- USER_MESSAGE, AI_RESPONSE, FILE_UPLOAD
    content         TEXT,
    metadata        JSONB,
    sequence_num    BIGINT NOT NULL,
    captured_at     TIMESTAMPTZ NOT NULL,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    UNIQUE (conversation_id, sequence_num)
);

-- Files / uploads metadata
CREATE TABLE uploaded_files (
    id              UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    event_id        UUID REFERENCES conversation_events(id) ON DELETE SET NULL,
    project_id      UUID NOT NULL REFERENCES projects(id) ON DELETE CASCADE,
    original_name   VARCHAR(500) NOT NULL,
    content_type    VARCHAR(255),
    size_bytes      BIGINT,
    storage_key     VARCHAR(1000) NOT NULL,
    checksum        VARCHAR(64),
    created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- Semantic memories extracted from conversations
CREATE TABLE semantic_memories (
    id              UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    project_id      UUID NOT NULL REFERENCES projects(id) ON DELETE CASCADE,
    memory_type     VARCHAR(50) NOT NULL,  -- ARCHITECTURE_DECISION, BUG, CONSTRAINT, TODO, etc.
    title           VARCHAR(500) NOT NULL,
    content         TEXT NOT NULL,
    source_event_id UUID REFERENCES conversation_events(id) ON DELETE SET NULL,
    embedding       vector(1536),
    importance      SMALLINT DEFAULT 5 CHECK (importance BETWEEN 1 AND 10),
    resolved        BOOLEAN DEFAULT FALSE,
    metadata        JSONB,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- Context snapshots (reconstructed context packages)
CREATE TABLE context_snapshots (
    id              UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    project_id      UUID NOT NULL REFERENCES projects(id) ON DELETE CASCADE,
    content         TEXT NOT NULL,
    token_count     INTEGER,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- Indexes
CREATE INDEX idx_conversation_events_conversation ON conversation_events(conversation_id, sequence_num);
CREATE INDEX idx_conversation_events_type ON conversation_events(event_type);
CREATE INDEX idx_semantic_memories_project ON semantic_memories(project_id);
CREATE INDEX idx_semantic_memories_type ON semantic_memories(project_id, memory_type);
CREATE INDEX idx_semantic_memories_embedding ON semantic_memories USING ivfflat (embedding vector_cosine_ops) WITH (lists = 100);
CREATE INDEX idx_conversations_project ON conversations(project_id);
CREATE INDEX idx_projects_user ON projects(user_id);
CREATE INDEX idx_uploaded_files_project ON uploaded_files(project_id);
