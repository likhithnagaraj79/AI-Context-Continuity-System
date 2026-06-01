'use client'

import { useAuthStore } from '@/store/auth'
import { api } from '@/lib/api'
import { useRouter } from 'next/navigation'
import type { AuthResponse, ApiResponse } from '@/types'

export function useAuth() {
  const { user, token, setAuth, logout } = useAuthStore()
  const router = useRouter()

  const login = async (email: string, password: string) => {
    const { data } = await api.post<ApiResponse<AuthResponse>>('/api/auth/login', { email, password })
    if (data.data) {
      setAuth(
        { id: data.data.userId, email: data.data.email, displayName: data.data.displayName },
        data.data.token
      )
      router.push('/dashboard')
    }
    return data
  }

  const register = async (email: string, password: string, displayName?: string) => {
    const { data } = await api.post<ApiResponse<AuthResponse>>('/api/auth/register', {
      email,
      password,
      displayName,
    })
    if (data.data) {
      setAuth(
        { id: data.data.userId, email: data.data.email, displayName: data.data.displayName },
        data.data.token
      )
      router.push('/dashboard')
    }
    return data
  }

  const signOut = () => {
    logout()
    router.push('/login')
  }

  return { user, token, isAuthenticated: !!token, login, register, signOut }
}
