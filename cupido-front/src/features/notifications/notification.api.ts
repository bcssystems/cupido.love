import { apiRequest } from '@/lib/apiClient'
import type { NotificationResponse } from './notification.types'

export const notificationApi = {
  list: () => apiRequest<NotificationResponse[]>('/users/me/notifications'),
  markRead: (notificationId: string) =>
    apiRequest<void>(`/users/me/notifications/${notificationId}/read`, { method: 'POST' }),
}
