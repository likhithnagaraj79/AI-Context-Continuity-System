import { useEffect, useState } from 'react'
import { db } from '~/lib/db'

function Popup() {
  const [pendingCount, setPendingCount] = useState(0)
  const [syncedCount, setSyncedCount] = useState(0)

  useEffect(() => {
    const loadCounts = async () => {
      const pending = await db.events.where('syncStatus').equals('pending').count()
      const synced = await db.events.where('syncStatus').equals('synced').count()
      setPendingCount(pending)
      setSyncedCount(synced)
    }
    loadCounts()
  }, [])

  return (
    <div style={{ padding: '16px', width: '280px', fontFamily: 'system-ui' }}>
      <h2 style={{ marginBottom: '12px', fontSize: '16px', fontWeight: 600 }}>
        AI Context Continuity
      </h2>
      <div style={{ display: 'flex', flexDirection: 'column', gap: '8px' }}>
        <div style={{ display: 'flex', justifyContent: 'space-between' }}>
          <span style={{ color: '#6b7280' }}>Pending sync</span>
          <span style={{ fontWeight: 500 }}>{pendingCount}</span>
        </div>
        <div style={{ display: 'flex', justifyContent: 'space-between' }}>
          <span style={{ color: '#6b7280' }}>Synced</span>
          <span style={{ fontWeight: 500, color: '#16a34a' }}>{syncedCount}</span>
        </div>
      </div>
    </div>
  )
}

export default Popup
