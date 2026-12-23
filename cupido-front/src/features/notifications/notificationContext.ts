import { createContext } from 'react'
import type { NotificationResponse } from './notification.types'

export interface NotificationContextValue {
  notifications: NotificationResponse[]
  unreadCount: number
  loading: boolean
  error: string
  refresh: () => Promise<void>
  markRead: (notificationId: string) => Promise<boolean>
}

export const NotificationContext = createContext<NotificationContextValue | null>(null)
