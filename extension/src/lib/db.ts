import Dexie, { Table } from 'dexie'

export interface CapturedEvent {
  id?: number
  conversationId: string
  platform: string
  eventType: 'USER_MESSAGE' | 'AI_RESPONSE' | 'FILE_UPLOAD'
  content: string
  metadata: Record<string, unknown>
  capturedAt: Date
  syncStatus: 'pending' | 'synced' | 'failed'
  retryCount: number
}

class AiContextDatabase extends Dexie {
  events!: Table<CapturedEvent>

  constructor() {
    super('aiContextDB')
    this.version(1).stores({
      events: '++id, conversationId, platform, syncStatus, capturedAt',
    })
  }
}

export const db = new AiContextDatabase()
