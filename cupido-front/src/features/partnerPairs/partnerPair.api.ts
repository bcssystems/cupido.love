import { apiRequest } from '@/lib/apiClient'
import type {
  PartnerPairResponse,
  PartnerQuestion,
  PartnerScoreResponse,
  SubmitPartnerAnswersRequest,
} from './partnerPair.types'

export const partnerPairApi = {
  create: () => apiRequest<PartnerPairResponse>('/users/me/partner-pairs', { method: 'POST' }),
  join: (code: string) =>
    apiRequest<PartnerPairResponse>(`/users/me/partner-pairs/join/${encodeURIComponent(code)}`, {
      method: 'POST',
    }),
  list: () => apiRequest<PartnerPairResponse[]>('/users/me/partner-pairs'),
  close: (pairId: string) =>
    apiRequest<void>(`/users/me/partner-pairs/${pairId}`, { method: 'DELETE' }),
  questions: (pairId: string) =>
    apiRequest<PartnerQuestion[]>(`/users/me/partner-pairs/${pairId}/questions`),
  submitAnswers: (pairId: string, payload: SubmitPartnerAnswersRequest) =>
    apiRequest<void>(`/users/me/partner-pairs/${pairId}/answers`, {
      method: 'POST',
      body: payload,
    }),
  score: (pairId: string) =>
    apiRequest<PartnerScoreResponse>(`/users/me/partner-pairs/${pairId}/score`),
}
