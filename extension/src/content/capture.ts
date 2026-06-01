import { detectPlatform, extractConversationId } from './platform-detectors'

let observer: MutationObserver | null = null

function captureEvent(
  eventType: 'USER_MESSAGE' | 'AI_RESPONSE',
  content: string,
  metadata: Record<string, unknown> = {}
) {
  const platform = detectPlatform()
  const conversationId = extractConversationId()

  chrome.runtime.sendMessage({
    type: 'CAPTURE_EVENT',
    payload: {
      platform,
      conversationId,
      eventType,
      content,
      metadata: { ...metadata, url: window.location.href },
      retryCount: 0,
    },
  })
}

function observeMessages() {
  if (observer) observer.disconnect()

  observer = new MutationObserver((mutations) => {
    for (const mutation of mutations) {
      for (const node of Array.from(mutation.addedNodes)) {
        if (!(node instanceof HTMLElement)) continue
        const platform = detectPlatform()
        if (platform === 'claude' && node.matches('[data-testid="user-human-turn"]')) {
          captureEvent('USER_MESSAGE', node.textContent || '')
        }
        if (platform === 'claude' && node.matches('[data-testid="ai-response"]')) {
          captureEvent('AI_RESPONSE', node.textContent || '')
        }
        if (platform === 'chatgpt' && node.matches('[data-message-author-role="user"]')) {
          captureEvent('USER_MESSAGE', node.textContent || '')
        }
        if (platform === 'chatgpt' && node.matches('[data-message-author-role="assistant"]')) {
          captureEvent('AI_RESPONSE', node.textContent || '')
        }
      }
    }
  })

  observer.observe(document.body, { childList: true, subtree: true })
}

observeMessages()
