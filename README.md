# AI Context Continuity System

A full-stack system for capturing, storing, and semantically retrieving AI conversation context — so you never lose the thread across sessions.

## Overview

The system consists of three parts that work together:

- **Backend** — Spring Boot REST API with semantic search, context reconstruction, and file storage
- **Frontend** — Next.js dashboard for browsing projects, conversations, memories, and reconstructed context packages
- **Browser Extension** — Captures conversations from ChatGPT and Claude.ai and syncs them to the backend in real time

## Architecture

```
Browser Extension (Plasmo)
    └── captures ChatGPT / Claude.ai sessions
    └── syncs via REST → Backend API

Frontend (Next.js 15)
    └── dashboard UI for projects, conversations, memories
    └── context reconstruction viewer

Backend (Spring Boot 3 / Java 21)
    ├── JWT authentication
    ├── Conversation & event storage (PostgreSQL + pgvector)
    ├── Semantic embedding & memory extraction (LangChain4j + OpenAI)
    ├── Semantic search over vector embeddings
    ├── Context reconstruction (summary packages)
    ├── File storage (MinIO)
    └── WebSocket support for live updates

Infrastructure (Docker Compose)
    ├── PostgreSQL 16 with pgvector
    ├── MinIO (object storage)
    ├── Redis (caching)
    ├── Prometheus + Grafana (metrics)
    └── Loki (log aggregation)
```

## Prerequisites

- Java 21
- Node.js 20+
- Docker & Docker Compose
- An OpenAI API key (for embeddings and chat)

## Getting Started

### 1. Start infrastructure

```bash
cd infra
docker compose up -d
```

Services started:

| Service    | URL                        |
|------------|----------------------------|
| PostgreSQL | localhost:5432             |
| MinIO      | localhost:9000 (API)       |
| MinIO UI   | localhost:9001             |
| Redis      | localhost:6379             |
| Prometheus | localhost:9090             |
| Grafana    | localhost:3001 (admin/admin)|
| Loki       | localhost:3100             |

### 2. Configure environment

```bash
cp .env.example .env
```

Edit `.env` and set at minimum:

```
OPENAI_API_KEY=sk-...
JWT_SECRET=<256-bit random string>
```

### 3. Run the backend

```bash
cd backend
./gradlew bootRun
```

The API starts on `http://localhost:8080`. Health check: `http://localhost:8080/actuator/health`

### 4. Run the frontend

```bash
cd frontend
npm install
npm run dev
```

Open `http://localhost:3000`

### 5. Build the browser extension

```bash
cd extension
npm install
npm run dev    # development (Chrome)
npm run build  # production build
```

Load the unpacked extension from `extension/build/chrome-mv3-dev` in Chrome's extension manager.

The extension captures conversations from:
- `chatgpt.com`
- `chat.openai.com`
- `claude.ai`

## API Endpoints

| Method | Path | Description |
|--------|------|-------------|
| POST | `/api/auth/register` | Register a new user |
| POST | `/api/auth/login` | Login and receive JWT |
| GET | `/api/projects` | List projects |
| POST | `/api/projects` | Create a project |
| POST | `/api/capture/event` | Ingest a captured conversation event |
| GET | `/api/conversations` | List conversations |
| GET | `/api/search` | Semantic search over memories |
| GET | `/api/context/{conversationId}` | Reconstruct a context package |
| POST | `/api/files/upload` | Upload a file |

## Tech Stack

| Layer | Technology |
|-------|-----------|
| Backend | Spring Boot 3.3, Java 21, jOOQ, Flyway |
| Auth | JWT (JJWT) + Spring Security |
| Database | PostgreSQL 16 + pgvector |
| AI / Embeddings | LangChain4j 0.35, OpenAI (`text-embedding-3-small`, `gpt-4o-mini`) |
| File Storage | MinIO |
| Caching | Caffeine |
| Frontend | Next.js 15, React 19, TypeScript, Tailwind CSS |
| UI Components | Radix UI, shadcn/ui pattern |
| State | Zustand, TanStack Query |
| Extension | Plasmo, Dexie (IndexedDB), TypeScript |
| Observability | Micrometer, Prometheus, Grafana, Loki, OpenTelemetry |

## Project Structure

```
.
├── backend/          # Spring Boot API
│   └── src/main/java/com/aicontext/app/
│       ├── auth/         # JWT auth
│       ├── capture/      # Event ingestion
│       ├── conversation/ # Conversation management
│       ├── reconstruction/ # Context package generation
│       ├── retrieval/    # Semantic search
│       ├── semantic/     # Embedding & memory extraction
│       ├── file/         # File upload/download
│       ├── project/      # Project management
│       └── storage/      # Domain models & repositories
├── frontend/         # Next.js dashboard
├── extension/        # Browser extension (Plasmo)
└── infra/            # Docker Compose + Prometheus config
```

## Running Tests

```bash
cd backend
./gradlew test
```

Tests use Testcontainers — Docker must be running. On macOS with Colima the Gradle config auto-detects the Colima socket.

## License

MIT
