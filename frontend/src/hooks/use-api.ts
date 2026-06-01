import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query'
import { api } from '@/lib/api'
import type { Project, Conversation, ConversationEvent, Memory, ContextPackage, ApiResponse } from '@/types'

// Projects
export function useProjects() {
  return useQuery({
    queryKey: ['projects'],
    queryFn: async () => {
      const { data } = await api.get<ApiResponse<Project[]>>('/api/projects')
      return data.data
    },
  })
}

export function useProject(id: string) {
  return useQuery({
    queryKey: ['projects', id],
    queryFn: async () => {
      const { data } = await api.get<ApiResponse<Project>>(`/api/projects/${id}`)
      return data.data
    },
    enabled: !!id,
  })
}

export function useCreateProject() {
  const qc = useQueryClient()
  return useMutation({
    mutationFn: (payload: { name: string; description?: string; platform?: string }) =>
      api.post<ApiResponse<Project>>('/api/projects', payload).then(r => r.data.data),
    onSuccess: () => qc.invalidateQueries({ queryKey: ['projects'] }),
  })
}

export function useDeleteProject() {
  const qc = useQueryClient()
  return useMutation({
    mutationFn: (id: string) => api.delete(`/api/projects/${id}`),
    onSuccess: () => qc.invalidateQueries({ queryKey: ['projects'] }),
  })
}

// Conversations
export function useConversations(projectId: string) {
  return useQuery({
    queryKey: ['conversations', projectId],
    queryFn: async () => {
      const { data } = await api.get<ApiResponse<Conversation[]>>(
        `/api/projects/${projectId}/conversations`
      )
      return data.data
    },
    enabled: !!projectId,
  })
}

export function useConversationEvents(projectId: string, conversationId: string) {
  return useQuery({
    queryKey: ['events', conversationId],
    queryFn: async () => {
      const { data } = await api.get<ApiResponse<ConversationEvent[]>>(
        `/api/projects/${projectId}/conversations/${conversationId}/events`
      )
      return data.data
    },
    enabled: !!conversationId,
  })
}

// Memories
export function useMemories(projectId: string) {
  return useQuery({
    queryKey: ['memories', projectId],
    queryFn: async () => {
      const { data } = await api.get<ApiResponse<Memory[]>>(
        `/api/projects/${projectId}/memories`
      )
      return data.data
    },
    enabled: !!projectId,
  })
}

export function useMemorySearch(projectId: string, query: string) {
  return useQuery({
    queryKey: ['memories', projectId, 'search', query],
    queryFn: async () => {
      const { data } = await api.get<ApiResponse<Memory[]>>(
        `/api/projects/${projectId}/memories/search`,
        { params: { q: query, limit: 20 } }
      )
      return data.data
    },
    enabled: !!projectId && query.length > 2,
  })
}

// Context reconstruction
export function useContext(projectId: string, query?: string, maxTokens?: number) {
  return useQuery({
    queryKey: ['context', projectId, query, maxTokens],
    queryFn: async () => {
      const { data } = await api.get<ApiResponse<ContextPackage>>(
        `/api/projects/${projectId}/context`,
        { params: { query, maxTokens: maxTokens ?? 16000 } }
      )
      return data.data
    },
    enabled: !!projectId,
    staleTime: 2 * 60 * 1000,
  })
}
