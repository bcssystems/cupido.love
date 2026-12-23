export type NotificationType = 'TWIN_RELEASED' | 'MATCH_RATED' | 'CAMPAIGN_CHANGED'

export interface NotificationResponse {
  notificationId: string
  type: NotificationType
  title: string
  body: string
  campaignId: string | null
  matchId: string | null
  createdAt: string
  readAt: string | null
}
