import { db } from '~/lib/db'
import { syncPendingEvents } from '~/lib/sync'

chrome.alarms.create('sync', { periodInMinutes: 1 })

chrome.alarms.onAlarm.addListener(async (alarm) => {
  if (alarm.name === 'sync') {
    await syncPendingEvents()
  }
})

chrome.runtime.onMessage.addListener((message, _sender, sendResponse) => {
  if (message.type === 'CAPTURE_EVENT') {
    db.events
      .add({ ...message.payload, syncStatus: 'pending', capturedAt: new Date() })
      .then((id) => sendResponse({ success: true, id }))
      .catch((err) => sendResponse({ success: false, error: err.message }))
    return true
  }
})
