import { useCallback, useEffect, useMemo, useState } from 'react'
import type { PropsWithChildren } from 'react'
import { authApi } from './auth.api'
import { AuthContext, type AuthStatus } from './authContext'
import { ApiError } from '@/lib/errors'
import type { UserResponse } from '@/types/api'

export function AuthProvider({ children }: PropsWithChildren) {
  const [status, setStatus] = useState<AuthStatus>('loading')
  const [user, setUser] = useState<UserResponse | null>(null)

  const reloadSession = useCallback(async () => {
    setStatus('loading')
    try {
      setUser(await authApi.getMe())
      setStatus('authenticated')
    } catch (error) {
      if (!(error instanceof ApiError) || error.status !== 401)
        console.warn('No se pudo restaurar la sesión')
      setUser(null)
      setStatus('anonymous')
    }
  }, [])

  const logout = useCallback(async () => {
    try {
      await authApi.logout()
    } finally {
      setUser(null)
      setStatus('anonymous')
    }
  }, [])

  useEffect(() => {
    queueMicrotask(() => void reloadSession())
  }, [reloadSession])
  const value = useMemo(
    () => ({ status, user, reloadSession, logout }),
    [logout, reloadSession, status, user],
  )
  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>
}
