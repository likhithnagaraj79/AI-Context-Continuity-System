export interface User {
  id: string
  email: string
  displayName: string | null
}

export interface AuthResponse {
  token: string
  userId: string
  email: string
  displayName: string | null
}

export interface Project {
  id: string
  name: string
  description: string | null
  platform: string | null
  createdAt: string
  updatedAt: string
}

export interface Conversation {
  id: string
  projectId: string
  platform: string
  externalId: string | null
  title: string | null
  startedAt: string
  endedAt: string | null
  createdAt: string
}

export interface ConversationEvent {
  id: string
  eventType: 'USER_MESSAGE' | 'AI_RESPONSE' | 'FILE_UPLOAD'
  content: string
  metadata: Record<string, unknown>
  sequenceNum: number
  capturedAt: string
}

export interface Memory {
  id: string
  memoryType: 'ARCHITECTURE_DECISION' | 'BUG' | 'CONSTRAINT' | 'TODO' | 'CODE_DISCUSSION' | 'CONTEXT'
  title: string
  content: string
  importance: number
  resolved: boolean
  createdAt: string
}

export interface ContextPackage {
  projectId: string
  projectName: string
  contextText: string
  estimatedTokens: number
  memories: { type: string; title: string; importance: number }[]
  generatedAt: string
}

export interface ApiResponse<T> {
  success: boolean
  data: T
  error: string | null
}
