import { apiRequest } from '@/lib/apiClient'
import type { CampaignResponse } from '@/features/campaigns/campaign.types'
import type { AssignmentPayload, CampaignPayload, QuestionPayload } from './admin.types'
import type { QuestionResponse } from '@/features/questionnaire/questionnaire.types'

export const adminApi = {
  createCampaign: (payload: CampaignPayload) =>
    apiRequest<CampaignResponse>('/admin/campaigns', { method: 'POST', body: payload }),
  updateCampaign: (campaignId: string, payload: Omit<CampaignPayload, 'slug'>) =>
    apiRequest<CampaignResponse>(`/admin/campaigns/${campaignId}`, {
      method: 'PUT',
      body: payload,
    }),
  transitionCampaign: (campaignId: string, status: CampaignResponse['status']) =>
    apiRequest<CampaignResponse>(`/admin/campaigns/${campaignId}/transition`, {
      method: 'POST',
      body: { status },
    }),
  createQuestion: (payload: QuestionPayload) =>
    apiRequest<QuestionResponse>('/admin/questions', { method: 'POST', body: payload }),
  assignQuestion: (campaignId: string, questionId: string, payload: AssignmentPayload) =>
    apiRequest<void>(`/admin/campaigns/${campaignId}/questions/${questionId}`, {
      method: 'POST',
      body: payload,
    }),
}
