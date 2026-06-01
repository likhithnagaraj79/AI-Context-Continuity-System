import { db } from './db'

const API_BASE = process.env.PLASMO_PUBLIC_API_URL || 'http://localhost:8080'

export async function syncPendingEvents() {
  const pending = await db.events
    .where('syncStatus')
    .equals('pending')
    .limit(50)
    .toArray()

  if (pending.length === 0) return

  const token = await getToken()
  if (!token) return

  for (const event of pending) {
    try {
      await fetch(`${API_BASE}/api/events`, {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
          Authorization: `Bearer ${token}`,
        },
        body: JSON.stringify(event),
      })
      await db.events.update(event.id!, { syncStatus: 'synced' })
    } catch {
      const retryCount = (event.retryCount || 0) + 1
      await db.events.update(event.id!, {
        syncStatus: retryCount >= 5 ? 'failed' : 'pending',
        retryCount,
      })
    }
  }
}

async function getToken(): Promise<string | null> {
  return new Promise((resolve) => {
    chrome.storage.local.get('token', (result) => {
      resolve(result.token || null)
    })
  })
}
