export function detectPlatform(): string {
  const host = window.location.hostname
  if (host.includes('claude.ai')) return 'claude'
  if (host.includes('chatgpt.com') || host.includes('chat.openai.com')) return 'chatgpt'
  return 'unknown'
}

export function extractConversationId(): string {
  const path = window.location.pathname
  // claude.ai/chat/<uuid>
  const claudeMatch = path.match(/\/chat\/([a-f0-9-]{36})/)
  if (claudeMatch) return claudeMatch[1]
  // chatgpt.com/c/<uuid>
  const chatgptMatch = path.match(/\/c\/([a-f0-9-]{36})/)
  if (chatgptMatch) return chatgptMatch[1]
  return path
}
