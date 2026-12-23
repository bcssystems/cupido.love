import { apiRequest } from '@/lib/apiClient'
import type { RateTwinPayload, ReportTwinPayload, TwinResponse } from './twin.types'

export const twinApi = {
  list: (campaignId: string) =>
    apiRequest<TwinResponse[]>(`/users/me/campaigns/${campaignId}/twins`),
  block: (matchId: string) =>
    apiRequest<void>(`/users/me/twins/${matchId}/block`, { method: 'POST' }),
  report: (matchId: string, payload: ReportTwinPayload) =>
    apiRequest<void>(`/users/me/twins/${matchId}/report`, { method: 'POST', body: payload }),
  rate: (matchId: string, payload: RateTwinPayload) =>
    apiRequest<void>(`/users/me/twins/${matchId}/rating`, { method: 'PUT', body: payload }),
}
