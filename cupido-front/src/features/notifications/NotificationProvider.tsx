import { useCallback, useEffect, useMemo, useState } from 'react'
import type { PropsWithChildren } from 'react'
import { useAuth } from '@/features/auth/useAuth'
import { ApiError } from '@/lib/errors'
import { notificationApi } from './notification.api'
import { NotificationContext } from './notificationContext'
import type { NotificationResponse } from './notification.types'

export function NotificationProvider({ children }: PropsWithChildren) {
  const { status } = useAuth()
  const [notifications, setNotifications] = useState<NotificationResponse[]>([])
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState('')
  const refresh = useCallback(async () => {
    if (status !== 'authenticated') return
    setLoading(true)
    setError('')
    try {
      const result = await notificationApi.list()
      setNotifications(
        [...result].sort((a, b) => Date.parse(b.createdAt) - Date.parse(a.createdAt)),
      )
    } catch (requestError) {
      if (!(requestError instanceof ApiError && requestError.status === 401))
        setError('No pudimos cargar tus notificaciones.')
    } finally {
      setLoading(false)
    }
  }, [status])
  const markRead = useCallback(
    async (notificationId: string) => {
      const previous = notifications
      setNotifications((current) =>
        current.map((item) =>
          item.notificationId === notificationId && !item.readAt
            ? { ...item, readAt: new Date().toISOString() }
            : item,
        ),
      )
      try {
        await notificationApi.markRead(notificationId)
        return true
      } catch {
        setNotifications(previous)
        return false
      }
    },
    [notifications],
  )
  useEffect(() => {
    queueMicrotask(() => void refresh())
  }, [refresh])
  const value = useMemo(
    () => ({
      notifications,
      unreadCount: notifications.filter((item) => !item.readAt).length,
      loading,
      error,
      refresh,
      markRead,
    }),
    [error, loading, markRead, notifications, refresh],
  )
  return <NotificationContext.Provider value={value}>{children}</NotificationContext.Provider>
}
